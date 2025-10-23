package com.example.lostandfound.ui.screens.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lostandfound.data.repository.AuthRepository
import com.example.lostandfound.data.repository.ClaimRepository
import com.example.lostandfound.data.repository.Resource
import com.example.lostandfound.model.Claim
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ClaimViewModel @Inject constructor(
    private val claimRepository: ClaimRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClaimUiState())
    val uiState: StateFlow<ClaimUiState> = _uiState.asStateFlow()

    fun onEvent(event: ClaimUiEvent) {
        when (event) {
            is ClaimUiEvent.MessageChanged -> _uiState.update { it.copy(message = event.message) }
            is ClaimUiEvent.SubmitClaim -> submitClaim(event.itemId, event.ownerId)
            ClaimUiEvent.DismissError -> _uiState.update { it.copy(error = null) }
            ClaimUiEvent.DismissSuccess -> _uiState.update { it.copy(isSuccess = false) }
        }
    }

    private fun submitClaim(itemId: String, ownerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val currentUser = authRepository.currentUser.first()

            if (currentUser == null) {
                _uiState.update { it.copy(isLoading = false, error = "You must be logged in to make a claim.") }
                return@launch
            }

            val claim = Claim(
                itemId = itemId,
                claimerId = currentUser.uid,
                ownerId = ownerId,
                message = _uiState.value.message
            )

            when (val result = claimRepository.createClaim(claim)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                else -> { /* No-op on Loading */ }
            }
        }
    }
}

data class ClaimUiState(
    val message: String = "",
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

sealed class ClaimUiEvent {
    data class MessageChanged(val message: String) : ClaimUiEvent()
    data class SubmitClaim(val itemId: String, val ownerId: String) : ClaimUiEvent()
    object DismissError : ClaimUiEvent()
    object DismissSuccess : ClaimUiEvent()
}
