package com.example.tasks

import com.example.tasks.data.SortOrder
import com.example.tasks.data.Task
import com.example.tasks.data.sortedWithOrder
import kotlinx.coroutines.flow.flowOf
import org.junit.Test

/** Подменяет реальный репозиторий в тестах ViewModel. */
class FakeTasksRepository(
    private val tasks: List<Task> = emptyList(),
    private val prefs: com.example.tasks.data.UserPreferences =
        com.example.tasks.data.UserPreferences(com.example.tasks.data.todayStartMillis(), SortOrder.DATE_ASC)
) : com.example.tasks.data.TasksRepository {

    val upserted: MutableList<Task> = mutableListOf()
    val deleted: MutableList<Task> = mutableListOf()
    var selectedDate: Long? = null
    var sortOrder: SortOrder? = null

    override val tasksFlow = flowOf(tasks.sortedWithOrder(prefs.sortOrder))
    override val preferences: kotlinx.coroutines.flow.Flow<com.example.tasks.data.UserPreferences> =
        flowOf(prefs)

    override fun task(id: Long) = flowOf(tasks.firstOrNull { it.id == id })

    override suspend fun upsert(task: Task) {
        upserted += task
    }

    override suspend fun delete(task: Task) {
        deleted += task
    }

    override suspend fun selectDate(date: Long) {
        selectedDate = date
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        this.sortOrder = sortOrder
    }
}
