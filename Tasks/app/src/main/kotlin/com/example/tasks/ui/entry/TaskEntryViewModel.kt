package com.example.tasks.ui.entry

import androidx.lifecycle.ViewModel
import com.example.tasks.data.Task
import com.example.tasks.data.TasksRepository
import com.example.tasks.data.todayStartMillis
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** Состояние формы новой задачи. */
data class TaskEntryUiState(
    val title: String = "",
    val description: String = "",
    val date: Long = todayStartMillis(),
    val timeMinutes: Int = DEFAULT_HOUR * 60,
    val isEntryValid: Boolean = false,
    /** Задача сохранена — экран возвращается назад. */
    val saved: Boolean = false
)

private const val DEFAULT_HOUR = 9
private const val MINUTES_PER_DAY = 24 * 60

/** ViewModel создания задачи. */
class TaskEntryViewModel(
    private val tasksRepository: TasksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskEntryUiState())
    val uiState: StateFlow<TaskEntryUiState> = _uiState.asStateFlow()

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
        if (!state.isEntryValid) return
        tasksRepository.upsert(
            Task(
                id = 0,
                title = state.title.trim(),
                description = state.description.trim(),
                date = state.date,
                timeMinutes = state.timeMinutes
            )
        )
        _uiState.update { it.copy(saved = true) }
    }

}
