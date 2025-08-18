package com.dailybox.management.ui.route.screentab.inventoryScreen.model


data class MovementUIState(
    val onClick: () -> Unit = {},
    val selectedChip: Chip = Chip.ALL
)

enum class Chip {
    ALL,
    SALES,
    PURCHASE,
    ADJUST
}

