package com.example.inventory.ui.item

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TIMEOUT_MILLIS = 5_000L

class ItemDetailsViewModel(
    savedStateHandle: SavedStateHandle,
    private val itemsRepository: ItemsRepository
) : ViewModel() {

    private val itemId: Int = checkNotNull(savedStateHandle.get<Int>("itemId"))

    val uiState: StateFlow<ItemDetailsUiState> = itemsRepository.getItemStream(itemId)
        .filterNotNull()
        .map { item ->
            ItemDetailsUiState(
                itemDetails = item.toItemDetails(),
                outOfStock = item.quantity <= 0
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(TIMEOUT_MILLIS),
            initialValue = ItemDetailsUiState()
        )

    fun reduceQuantityByOne() {
        viewModelScope.launch {
            // Читаем элемент из репозитория, а не из uiState: в состоянии
            // ещё может лежать initialValue, если UI ещё не подписан.
            val currentItem = itemsRepository.getItemStream(itemId)
                .filterNotNull()
                .first()
            if (currentItem.quantity > 0) {
                itemsRepository.updateItem(currentItem.copy(quantity = currentItem.quantity - 1))
            }
        }
    }

    suspend fun deleteItem() {
        itemsRepository.deleteItem(uiState.value.itemDetails.toItem())
    }
}

class ItemDetailsViewModelFactory(
    private val itemId: Int,
    private val repository: ItemsRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        require(modelClass.isAssignableFrom(ItemDetailsViewModel::class.java))
        return ItemDetailsViewModel(
            SavedStateHandle(mapOf("itemId" to itemId)),
            repository
        ) as T
    }
}
