package com.example.inventory.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.inventory.ui.home.HomeScreen
import com.example.inventory.ui.itemsRepository
import com.example.inventory.ui.item.ItemDetailsScreen
import com.example.inventory.ui.item.ItemEditScreen
import com.example.inventory.ui.item.ItemEntryScreen

@Composable
fun InventoryApp() {
    val navController = rememberNavController()
    val repository = LocalContext.current.itemsRepository()

    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            HomeScreen(
                onAddItem = { navController.navigate("itemEntry") },
                onItemClick = { id -> navController.navigate("item/$id") }
            )
        }

        composable("itemEntry") {
            ItemEntryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = "item/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { entry ->
            val itemId = entry.arguments?.getInt("itemId") ?: 0
            ItemDetailsScreen(
                itemId = itemId,
                onBack = { navController.popBackStack() },
                onEdit = { id -> navController.navigate("itemEdit/$id") }
            )
        }

        composable(
            route = "itemEdit/{itemId}",
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { entry ->
            val itemId = entry.arguments?.getInt("itemId") ?: 0
            ItemEditScreen(
                itemId = itemId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
