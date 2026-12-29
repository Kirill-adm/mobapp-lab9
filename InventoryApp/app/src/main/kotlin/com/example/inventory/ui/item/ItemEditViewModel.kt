package com.example.inventory.ui.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class ItemEditViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemsRepository: ItemsRepository
) : ViewModel() {

    private val itemId: Int = checkNotNull(savedStateHandle.get<Int>("itemId"))

    private val _itemUiState = MutableStateFlow(ItemUiState())
    val itemUiState: StateFlow<ItemUiState> = _itemUiState.asStateFlow()

    init {
        viewModelScope.launch {
            _itemUiState.value = itemsRepository.getItemStream(itemId)
                .filterNotNull()
                .first()
                .toItemUiState(true)
        }
    }

    fun updateUiState(itemDetails: ItemDetails) {
        _itemUiState.value = ItemUiState(
            itemDetails = itemDetails,
            isEntryValid = validateInput(itemDetails)
        )
    }

    private fun validateInput(itemDetails: ItemDetails): Boolean {
        return itemDetails.name.isNotBlank() &&
            itemDetails.price.toDoubleOrNull() != null &&
            itemDetails.quantity.toIntOrNull() != null
    }

    suspend fun saveItem() {
        if (validateInput(_itemUiState.value.itemDetails)) {
            itemsRepository.updateItem(_itemUiState.value.itemDetails.toItem())
        }
    }
}

class ItemEditViewModelFactory(
    private val itemId: Int,
    private val repository: ItemsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ItemEditViewModel::class.java))
        return ItemEditViewModel(
            SavedStateHandle(mapOf("itemId" to itemId)),
            repository
        ) as T
    }
}
