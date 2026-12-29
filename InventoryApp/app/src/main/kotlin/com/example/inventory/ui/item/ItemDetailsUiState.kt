package com.example.inventory.ui.item

data class ItemDetailsUiState(
    val itemDetails: ItemDetails = ItemDetails(),
    val outOfStock: Boolean = false
)
