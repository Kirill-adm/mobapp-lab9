package com.example.tasks.data

import android.content.Context

interface AppContainer {
    val tasksRepository: TasksRepository
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    private val database = TaskDatabase.getDatabase(context)

    override val tasksRepository: TasksRepository by lazy {
        // DataStore — такая же зависимость репозитория, как и DAO.
        OfflineTasksRepository(database.taskDao(), context.userPreferencesDataStore)
    }
}
