package com.example.inventory

import androidx.lifecycle.SavedStateHandle
import com.example.inventory.data.Item
import com.example.inventory.rules.TestDispatcherRule
import com.example.inventory.ui.item.ItemDetailsViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

/**
 * Тесты экрана сведений об элементе.
 *
 * uiState собирается через stateIn(WhileSubscribed): без подписчика
 * значение равно initialValue, поэтому перед проверками ожидаем реальный
 * элемент через first { ... }. Такой first сам подписывается на поток и
 * после получения элемента завершается, не оставляя висящих корутин.
 */
class ItemDetailsViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val item = Item(id = 1, name = "Яблоки", price = 10.0, quantity = 2)

    private fun viewModel(repository: FakeItemsRepository): ItemDetailsViewModel =
        ItemDetailsViewModel(SavedStateHandle(mapOf("itemId" to 1)), repository)

    private suspend fun loadItem(vm: ItemDetailsViewModel) =
        vm.uiState.first { it.itemDetails.id != 0 }

    @Test
    fun itemDetails_reduceQuantity_decrementsQuantity() = runTest {
        val repository = FakeItemsRepository(listOf(item))
        val vm = viewModel(repository)
        loadItem(vm)

        vm.reduceQuantityByOne()

        assertEquals(1, repository.items.first().quantity)
        assertEquals("1", vm.uiState.value.itemDetails.quantity)
    }

    @Test
    fun itemDetails_quantityZero_outOfStockIsTrue() = runTest {
        val repository = FakeItemsRepository(listOf(item.copy(quantity = 0)))
        val vm = viewModel(repository)
        loadItem(vm)

        vm.reduceQuantityByOne()

        assertTrue(vm.uiState.value.outOfStock)
        assertTrue(repository.items.first().quantity == 0)
    }

    @Test
    fun itemDetails_quantityGreaterThanZero_outOfStockIsFalse() = runTest {
        val repository = FakeItemsRepository(listOf(item))
        val vm = viewModel(repository)
        loadItem(vm)

        assertFalse(vm.uiState.value.outOfStock)
    }

    @Test
    fun itemDetails_deleteItem_removesFromRepository() = runTest {
        val repository = FakeItemsRepository(listOf(item))
        val vm = viewModel(repository)
        loadItem(vm)

        vm.deleteItem()

        assertTrue(repository.items.isEmpty())
    }
}
