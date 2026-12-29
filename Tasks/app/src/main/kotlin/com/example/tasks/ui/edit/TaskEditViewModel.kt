package com.example.tasks.ui.edit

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

/** Состояние формы редактирования. */
data class TaskEditUiState(
    val task: Task? = null,
    val title: String = "",
    val description: String = "",
    val date: Long = 0L,
    val timeMinutes: Int = 0,
    val isEntryValid: Boolean = false,
    val saved: Boolean = false,
    val isLoading: Boolean = true
)

/** ViewModel редактирования: поля заполняются из Room один раз в init. */
class TaskEditViewModel(
    private val taskId: Long,
    private val tasksRepository: TasksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskEditUiState())
    val uiState: StateFlow<TaskEditUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            // filterNotNull().first(): ждём первое реальное значение из базы.
            val task = tasksRepository.task(taskId).filterNotNull().first()
            _uiState.update {
                it.copy(
                    task = task,
                    title = task.title,
                    description = task.description,
                    date = task.date,
                    timeMinutes = task.timeMinutes,
                    isEntryValid = task.title.isNotBlank(),
                    isLoading = false
                )
            }
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(title = title, isEntryValid = title.isNotBlank()) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun selectDate(date: Long) {
        _uiState.update { it.copy(date = date) }
    }

    fun selectTime(minutesOfDay: Int) {
        _uiState.update { it.copy(timeMinutes = minutesOfDay.coerceIn(0, MINUTES_PER_DAY - 1)) }
    }

    suspend fun save() {
        val state = _uiState.value
        val base = state.task
        if (!state.isEntryValid || base == null) return
        tasksRepository.upsert(
            base.copy(
                title = state.title.trim(),
                description = state.description.trim(),
                date = state.date,
                timeMinutes = state.timeMinutes
            )
        )
        _uiState.update { it.copy(saved = true) }
    }

    private companion object {
        const val MINUTES_PER_DAY = 24 * 60
    }
}
