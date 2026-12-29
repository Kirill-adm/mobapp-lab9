package com.example.tasks.data

/** Настройки пользователя из DataStore: выбранная дата и порядок сортировки. */
data class UserPreferences(
    val selectedDate: Long,
    val sortOrder: SortOrder
)
