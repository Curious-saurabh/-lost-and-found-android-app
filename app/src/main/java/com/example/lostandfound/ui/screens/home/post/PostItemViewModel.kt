package com.example.lostandfound.ui.screens.home.post

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lostandfound.data.repository.AuthRepository
import com.example.lostandfound.data.repository.ItemRepository
import com.example.lostandfound.data.repository.Resource
import com.example.lostandfound.data.repository.StorageRepository
import com.example.lostandfound.model.Item
import com.example.lostandfound.model.ItemType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PostItemViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PostItemUiState())
    val uiState: StateFlow<PostItemUiState> = _uiState.asStateFlow()

    fun onEvent(event: PostItemUiEvent) {
        when (event) {
            is PostItemUiEvent.TitleChanged -> _uiState.update { it.copy(title = event.title) }
            is PostItemUiEvent.DescriptionChanged -> _uiState.update { it.copy(description = event.description) }
            is PostItemUiEvent.ItemTypeChanged -> _uiState.update { it.copy(itemType = event.itemType) }
            is PostItemUiEvent.CategoryChanged -> _uiState.update { it.copy(category = event.category) }
            is PostItemUiEvent.ImageUrisChanged -> _uiState.update { it.copy(imageUris = event.uris) }
            PostItemUiEvent.Submit -> submitItem()
            PostItemUiEvent.DismissError -> _uiState.update { it.copy(error = null) }
            PostItemUiEvent.DismissSuccess -> _uiState.update { it.copy(isSuccess = false, title = "", description = "", category = "", imageUris = emptyList()) }
        }
    }

    private fun submitItem() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            val currentUser = authRepository.currentUser.first()

            if (currentUser == null) {
                _uiState.update { it.copy(isLoading = false, error = "You must be logged in to post an item.") }
                return@launch
            }

            // Step 1: Upload images to Firebase Storage
            val imageUrls = _uiState.value.imageUris.map { uriString ->
                async { storageRepository.uploadImage(Uri.parse(uriString)) }
            }.awaitAll().mapNotNull {
                when (it) {
                    is Resource.Success -> it.data
                    is Resource.Error -> {
                        _uiState.update { state -> state.copy(isLoading = false, error = it.message) }
                        return@launch
                    }
                    else -> null
                }
            }

            // Step 2: Create Item with the uploaded image URLs
            val item = Item(
                title = _uiState.value.title,
                description = _uiState.value.description,
                type = _uiState.value.itemType,
                categories = listOf(_uiState.value.category).filter { it.isNotBlank() },
                ownerId = currentUser.uid,
                images = imageUrls
                // TODO: Handle location data
            )

            // Step 3: Add the item to Firestore
            when (val result = itemRepository.addItem(item)) {
                is Resource.Success -> {
                    _uiState.update { it.copy(isLoading = false, isSuccess = true) }
                }
                is Resource.Error -> {
                    _uiState.update { it.copy(isLoading = false, error = result.message) }
                }
                is Resource.Loading -> { /* Handled by isLoading state */ }
            }
        }
    }
}

data class PostItemUiState(
    val title: String = "",
    val description: String = "",
    val itemType: ItemType = ItemType.LOST,
    val category: String = "",
    val imageUris: List<String> = emptyList(),
    val isLoading: Boolean = false,
    val isSuccess: Boolean = false,
    val error: String? = null
)

sealed class PostItemUiEvent {
    data class TitleChanged(val title: String) : PostItemUiEvent()
    data class DescriptionChanged(val description: String) : PostItemUiEvent()
    data class ItemTypeChanged(val itemType: ItemType) : PostItemUiEvent()
    data class CategoryChanged(val category: String) : PostItemUiEvent()
    data class ImageUrisChanged(val uris: List<String>) : PostItemUiEvent()
    object Submit : PostItemUiEvent()
    object DismissError : PostItemUiEvent()
    object DismissSuccess : PostItemUiEvent()
}
