package com.dailybox.management.ui.route.screentab.inventoryScreen.model

sealed class TabData {
    data class WithProduct(
        val productName: String,
        val volume: String,
        val unitPrice: String,
        val casePrice: String
    ) : TabData()

    data class WithStock(
        val name: String,
        val stockAvailable: Int
    ) : TabData()
}
