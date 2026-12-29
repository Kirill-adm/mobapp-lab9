package com.example.tasks

import com.example.tasks.rules.TestDispatcherRule
import com.example.tasks.ui.entry.TaskEntryViewModel
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TaskEntryViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val repository = FakeTasksRepository()

    @Test
    fun taskEntry_emptyTitle_entryIsNotValid() {
        val viewModel = TaskEntryViewModel(repository)

        assertFalse(viewModel.uiState.value.isEntryValid)
    }

    @Test
    fun taskEntry_validTitle_entryBecomesValid() {
        val viewModel = TaskEntryViewModel(repository)

        viewModel.updateTitle("Купить хлеб")

        assertTrue(viewModel.uiState.value.isEntryValid)
    }

    @Test
    fun taskEntry_saveItem_insertsIntoRepository() = runTest {
        val viewModel = TaskEntryViewModel(repository)
        viewModel.updateTitle("Купить хлеб")
        viewModel.updateDescription("в субботу")
        viewModel.selectDate(com.example.tasks.data.todayStartMillis())
        viewModel.selectTime(10 * 60 + 30)

        viewModel.save()

        assertEquals(1, repository.upserted.size)
        assertEquals("Купить хлеб", repository.upserted.first().title)
        assertEquals(10 * 60 + 30, repository.upserted.first().timeMinutes)
    }

    @Test
    fun taskEntry_saveInvalidTitle_doesNotInsert() = runTest {
        val viewModel = TaskEntryViewModel(repository)

        viewModel.save()

        assertTrue(repository.upserted.isEmpty())
    }
}
