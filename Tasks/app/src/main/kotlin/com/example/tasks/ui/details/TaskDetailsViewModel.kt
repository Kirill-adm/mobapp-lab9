package com.example.tasks.ui.details

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Состояние экрана деталей. */
data class TaskDetailsUiState(
    val task: Task? = null,
    val deleted: Boolean = false
)

/** ViewModel деталей: загрузка по id, удаление. */
class TaskDetailsViewModel(
    private val taskId: Long,
    private val tasksRepository: TasksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskDetailsUiState())
    val uiState: StateFlow<TaskDetailsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // Берём первое не-null значение: задача из базы, а не initialValue состояния.
            val task = tasksRepository.task(taskId).filterNotNull().first()
            _uiState.update { it.copy(task = task) }
        }
    }

    suspend fun delete() {
        val task = _uiState.value.task ?: return
        tasksRepository.delete(task)
        _uiState.update { it.copy(deleted = true) }
    }
}
