package com.example.tasks.ui

import android.content.Context
import com.example.tasks.TasksApplication
import com.example.tasks.data.TasksRepository

/** Достаём репозиторий из контейнера приложения: экраны не создают зависимости сами. */
fun Context.tasksRepository(): TasksRepository =
    (applicationContext as TasksApplication).container.tasksRepository
