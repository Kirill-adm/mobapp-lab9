package com.example.tasks

import android.app.Application
import com.example.tasks.data.AppContainer
import com.example.tasks.data.DefaultAppContainer

/** Контейнер зависимостей: создаётся один раз в Application. */
class TasksApplication : Application() {
    lateinit var container: AppContainer

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer(this)
    }
}
