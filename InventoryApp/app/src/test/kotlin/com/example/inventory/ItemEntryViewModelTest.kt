package com.example.inventory

import com.example.inventory.rules.TestDispatcherRule
import com.example.inventory.ui.item.ItemDetails
import com.example.inventory.ui.item.ItemEntryViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ItemEntryViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val repository = FakeItemsRepository()

    @Test
    fun itemEntry_emptyInput_entryIsNotValid() {
        val viewModel = ItemEntryViewModel(repository)

        assertFalse(viewModel.itemUiState.value.isEntryValid)
    }

    @Test
    fun itemEntry_validInput_entryBecomesValid() {
        val viewModel = ItemEntryViewModel(repository)

        viewModel.updateUiState(ItemDetails(name = "Молоко", price = "89.9", quantity = "3"))

        assertTrue(viewModel.itemUiState.value.isEntryValid)
    }

    @Test
    fun itemEntry_saveItem_insertsItemIntoRepository() = runTest {
        val viewModel = ItemEntryViewModel(repository)
        viewModel.updateUiState(ItemDetails(name = "Хлеб", price = "45.0", quantity = "2"))

        viewModel.saveItem()

        assertEquals(1, repository.items.size)
        assertEquals("Хлеб", repository.items.first().name)
        assertEquals(45.0, repository.items.first().price, 0.001)
    }

    @Test
    fun itemEntry_saveInvalidItem_doesNotInsert() = runTest {
        val viewModel = ItemEntryViewModel(repository)
        viewModel.updateUiState(ItemDetails(name = "", price = "abc", quantity = ""))

        viewModel.saveItem()

        assertTrue(repository.items.isEmpty())
    }
}
