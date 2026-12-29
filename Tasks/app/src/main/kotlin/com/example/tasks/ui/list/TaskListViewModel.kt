package com.example.tasks.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import com.example.tasks.data.addDays
import com.example.tasks.data.formatDate
import com.example.tasks.data.todayStartMillis
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Состояние экрана списка. */
data class TaskListUiState(
    val tasks: List<Task> = emptyList(),
    val selectedDate: Long = todayStartMillis(),
    val selectedDateLabel: String = "",
    val sortOrder: SortOrder = SortOrder.DATE_ASC,
    val canGoPrevious: Boolean = false
)

/** ViewModel списка задач. */
class TaskListViewModel(
    private val tasksRepository: TasksRepository
) : ViewModel() {

    val uiState: StateFlow<TaskListUiState> =
        combine(tasksRepository.preferences, tasksRepository.tasksFlow) { prefs, tasks ->
            TaskListUiState(
                tasks = tasks,
                selectedDate = prefs.selectedDate,
                selectedDateLabel = formatDate(prefs.selectedDate),
                sortOrder = prefs.sortOrder,
                canGoPrevious = prefs.selectedDate > todayStartMillis()
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = TaskListUiState()
        )

    fun goNextDay() {
        viewModelScope.launch {
            tasksRepository.selectDate(addDays(uiState.value.selectedDate, 1))
        }
    }

    fun goPreviousDay() {
        val current = uiState.value.selectedDate
        if (current <= todayStartMillis()) return
        viewModelScope.launch {
            tasksRepository.selectDate(addDays(current, -1))
        }
    }

    fun selectDate(date: Long) {
        viewModelScope.launch { tasksRepository.selectDate(date) }
    }

    fun setSortOrder(sortOrder: SortOrder) {
        viewModelScope.launch { tasksRepository.setSortOrder(sortOrder) }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch { tasksRepository.delete(task) }
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
