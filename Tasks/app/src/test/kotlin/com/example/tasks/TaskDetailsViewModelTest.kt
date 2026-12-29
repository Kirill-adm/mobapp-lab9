package com.example.tasks

import com.example.tasks.rules.TestDispatcherRule
import com.example.tasks.ui.details.TaskDetailsViewModel
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class TaskDetailsViewModelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    private val task = com.example.tasks.data.Task(42, "Учить 코틀린", "про毎日", com.example.tasks.data.todayStartMillis(), 9 * 60)
    private val repository = FakeTasksRepository(listOf(task))

    @Test
    fun taskDetails_loadsTaskById() = runTest {
        val viewModel = TaskDetailsViewModel(task.id, repository)

        assertEquals(task.title, viewModel.uiState.value.task?.title)
    }

    @Test
    fun taskDetails_delete_removesTaskFromRepository() = runTest {
        val viewModel = TaskDetailsViewModel(task.id, repository)

        viewModel.delete()

        assertEquals(listOf(task), repository.deleted)
        assertTrue(viewModel.uiState.value.deleted)
    }
}
