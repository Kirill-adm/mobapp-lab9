package com.example.tasks.data

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Репозиторий: задачи в Room, настройки и дата — в DataStore.
 *
 * DataStore передаётся в репозиторий как зависимость через конструктор,
 * поэтому репозиторий остаётся тестируемым (DataStore можно подменить).
 */
class OfflineTasksRepository(
    private val taskDao: TaskDao,
    private val dataStore: DataStore<Preferences>
) : TasksRepository {

    override val preferences: Flow<UserPreferences> = dataStore.preferencesFlow()

    /**
     * Смена даты или порядка переподписывает запрос к Room (flatMapLatest),
     * поэтому список всегда соответствует настройкам из DataStore.
     */
    override val tasksFlow: Flow<List<Task>> = preferences
        .flatMapLatest { prefs ->
            taskDao.getTasksForDate(prefs.selectedDate).map { tasks ->
                tasks.sortedWithOrder(prefs.sortOrder)
            }
        }
        .distinctUntilChanged()

    override fun task(id: Long): Flow<Task?> = taskDao.getTask(id)

    override suspend fun upsert(task: Task) {
        if (task.id == 0L) {
            taskDao.insert(task)
        } else {
            taskDao.update(task)
        }
    }

    override suspend fun delete(task: Task) {
        taskDao.delete(task)
    }

    override suspend fun selectDate(date: Long) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.selectedDate] = date }
    }

    override suspend fun setSortOrder(sortOrder: SortOrder) {
        dataStore.edit { prefs -> prefs[PreferencesKeys.sortOrder] = sortOrder.name }
    }
}
