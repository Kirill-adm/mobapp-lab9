package com.example.inventory.ui.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ItemEntryViewModel(private val itemsRepository: ItemsRepository) : ViewModel() {

    private val _itemUiState = MutableStateFlow(ItemUiState())
    val itemUiState: StateFlow<ItemUiState> = _itemUiState.asStateFlow()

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
            itemsRepository.insertItem(_itemUiState.value.itemDetails.toItem())
        }
    }
}

class ItemEntryViewModelFactory(
    private val repository: ItemsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ItemEntryViewModel::class.java))
        return ItemEntryViewModel(repository) as T
    }
}
