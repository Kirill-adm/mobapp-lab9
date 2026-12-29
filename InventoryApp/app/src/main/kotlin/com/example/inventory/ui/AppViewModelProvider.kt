package com.example.inventory.ui

import android.content.Context
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.inventory.InventoryApplication
import com.example.inventory.data.ItemsRepository
import com.example.inventory.ui.home.HomeViewModel
import com.example.inventory.ui.item.ItemEntryViewModel

/**
 * Внутри initializer получатель — CreationExtras, поэтому приложение
 * достаётся из APPLICATION_KEY, а не из Context.
 */
fun CreationExtras.inventoryApplication(): InventoryApplication =
    this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as InventoryApplication

/** Репозиторий для экранов, которые создают ViewModel вручную. */
fun Context.itemsRepository(): ItemsRepository =
    (applicationContext as InventoryApplication).container.itemsRepository

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            ItemEntryViewModel(inventoryApplication().container.itemsRepository)
        }
        initializer {
            HomeViewModel(inventoryApplication().container.itemsRepository)
        }
    }
}
