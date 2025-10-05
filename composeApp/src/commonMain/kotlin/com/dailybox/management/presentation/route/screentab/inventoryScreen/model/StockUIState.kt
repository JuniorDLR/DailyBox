package com.dailybox.management.presentation.route.screentab.inventoryScreen.model


data class StockUIState(
    val searchByName: String = "",
    val nameProduct: String = "",
    val stockAmount: Int = 0,
    val uiState: UiState = UiState.LOADING
)