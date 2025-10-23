package com.example.lostandfound.ui.screens.home.lost

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lostandfound.data.repository.ItemRepository
import com.example.lostandfound.data.repository.Resource
import com.example.lostandfound.model.Item
import com.example.lostandfound.model.ItemType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LostItemsViewModel @Inject constructor(
    private val itemRepository: ItemRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LostItemsUiState())
    val uiState: StateFlow<LostItemsUiState> = _uiState.asStateFlow()

    init {
        fetchLostItems()
    }

    fun fetchLostItems(
        category: String? = null,
        searchQuery: String? = null,
        pageSize: Long = 10
    ) {
        viewModelScope.launch {
            itemRepository.getItems(ItemType.LOST, category, searchQuery, pageSize)
                .collect { result ->
                    when (result) {
                        is Resource.Success -> {
                            _uiState.update {
                                it.copy(items = result.data, isLoading = false, error = null)
                            }
                        }
                        is Resource.Error -> {
                            _uiState.update {
                                it.copy(error = result.message, isLoading = false)
                            }
                        }
                        Resource.Loading -> {
                            _uiState.update {
                                it.copy(isLoading = true, error = null)
                            }
                        }
                    }
                }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}

data class LostItemsUiState(
    val items: List<Item> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
