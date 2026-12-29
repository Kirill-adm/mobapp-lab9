package com.example.inventory

import com.example.inventory.data.Item
import com.example.inventory.data.ItemsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map

/** Репозиторий в памяти: заменяет Room в тестах ViewModel. */
class FakeItemsRepository(initial: List<Item> = emptyList()) : ItemsRepository {

    private val state = MutableStateFlow(initial)

    val items: List<Item> get() = state.value

    override fun getAllItemsStream(): Flow<List<Item>> = state

    override fun getItemStream(id: Int): Flow<Item?> = state.map { items ->
        items.firstOrNull { it.id == id }
    }

    override suspend fun insertItem(item: Item) {
        val newItem = if (item.id == 0) item.copy(id = (state.value.maxOfOrNull { it.id } ?: 0) + 1) else item
        state.value = state.value + newItem
    }

    override suspend fun deleteItem(item: Item) {
        state.value = state.value - item
    }

    override suspend fun updateItem(item: Item) {
        state.value = state.value.map { if (it.id == item.id) item else it }
    }
}
