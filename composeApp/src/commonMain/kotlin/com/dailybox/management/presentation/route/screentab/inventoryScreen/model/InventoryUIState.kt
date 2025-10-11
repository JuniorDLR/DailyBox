package com.dailybox.management.presentation.route.screentab.inventoryScreen.model

data class InventoryUIState(
    val productUIState: ProductUIState = ProductUIState(),
    val movementUiState: MovementUIState = MovementUIState(),
    val stockUiState: StockUIState = StockUIState()
)

enum class UiState {
    LOADING,
    EMPTY,
    SUCCESS,
    ERROR
}

enum class HandleProcessField {
    NONE,
    PRODUCT,
    STOCK
}

