package com.example.lostandfound.ui.screens.home.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lostandfound.data.repository.AuthRepository
import com.example.lostandfound.data.repository.ItemRepository
import com.example.lostandfound.data.repository.Resource
import com.example.lostandfound.model.Item
import com.google.firebase.auth.FirebaseUser
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val itemRepository: ItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val currentUser = authRepository.currentUser.first()
            _uiState.update { it.copy(currentUser = currentUser) }
            currentUser?.uid?.let { fetchUserItems(it) }
        }
    }

    private fun fetchUserItems(userId: String) {
        viewModelScope.launch {
            itemRepository.getItemsForUser(userId).collect { result ->
                when (result) {
                    is Resource.Success -> {
                        _uiState.update { it.copy(postedItems = result.data, isLoading = false) }
                    }
                    is Resource.Error -> {
                        _uiState.update { it.copy(error = result.message, isLoading = false) }
                    }
                    is Resource.Loading -> {
                        _uiState.update { it.copy(isLoading = true) }
                    }
                }
            }
        }
    }

    fun onSignOut() {
        viewModelScope.launch {
            authRepository.signOut()
            // The auth state listener in AuthViewModel should handle navigation
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class ProfileUiState(
    val currentUser: FirebaseUser? = null,
    val postedItems: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
