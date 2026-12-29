package com.example.tasks.data

import kotlinx.coroutines.flow.Flow

/** Интерфейс репозитория: экраны не знают, откуда берутся данные. */
interface TasksRepository {

    /** Задачи на дату из DataStore, с порядком из DataStore. */
    val tasksFlow: Flow<List<Task>>

    /** Задача по id. */
    fun task(id: Long): Flow<Task?>

    /** Настройки пользователя (выбранная дата и сортировка). */
    val preferences: Flow<UserPreferences>

    /** Вставка новой задачи (id = 0) или обновление существующей. */
    suspend fun upsert(task: Task)

    suspend fun delete(task: Task)

    suspend fun selectDate(date: Long)

    suspend fun setSortOrder(sortOrder: SortOrder)
}
