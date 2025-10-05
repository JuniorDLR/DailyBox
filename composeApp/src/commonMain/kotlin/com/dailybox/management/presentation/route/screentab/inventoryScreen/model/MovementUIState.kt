package com.dailybox.management.presentation.route.screentab.inventoryScreen.model


data class MovementUIState(
    val selectedChipMovement: ChipMovement = ChipMovement.ALL,
    val uiState: UiState = UiState.LOADING
)

enum class ChipMovement {
    ALL,
    SALES,
    PURCHASE,
    ADJUST
}

