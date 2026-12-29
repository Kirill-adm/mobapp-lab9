package com.example.inventory.ui.home

import com.example.inventory.data.Item
import java.text.NumberFormat

data class HomeUiState(val items: List<ItemEntry> = emptyList())

data class ItemEntry(
    val id: Int,
    val name: String,
    val price: String,
    val quantity: String
)

fun Item.toItemEntry(): ItemEntry = ItemEntry(
    id = id,
    name = name,
    price = NumberFormat.getCurrencyInstance().format(price),
    quantity = quantity.toString()
)
