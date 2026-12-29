package com.example.tasks.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.tasks.ui.details.TaskDetailsScreen
import com.example.tasks.ui.details.TaskDetailsViewModel
import com.example.tasks.ui.edit.TaskEditScreen
import com.example.tasks.ui.edit.TaskEditViewModel
import com.example.tasks.ui.entry.TaskEntryScreen
import com.example.tasks.ui.entry.TaskEntryViewModel
import com.example.tasks.ui.list.TaskListScreen
import com.example.tasks.ui.list.TaskListViewModel

@Composable
fun TasksApp() {
    val navController = rememberNavController()
    val repository = LocalContext.current.tasksRepository()

    NavHost(navController = navController, startDestination = "tasks") {
        composable("tasks") {
            TaskListScreen(
                viewModel = TaskListViewModel(repository),
                onAddTask = { navController.navigate("taskEntry") },
                onTaskClick = { taskId -> navController.navigate("taskDetails/$taskId") }
            )
        }

        composable("taskEntry") {
            TaskEntryScreen(
                viewModel = TaskEntryViewModel(repository),
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "taskDetails/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { entry ->
            val taskId = entry.arguments?.getLong("taskId") ?: 0L
            TaskDetailsScreen(
                viewModel = TaskDetailsViewModel(taskId, repository),
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate("taskEdit/$id") }
            )
        }

        composable(
            route = "taskEdit/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.LongType })
        ) { entry ->
            val taskId = entry.arguments?.getLong("taskId") ?: 0L
            TaskEditScreen(
                viewModel = TaskEditViewModel(taskId, repository),
                onBack = { navController.popBackStack() }
            )
        }
    }
}
