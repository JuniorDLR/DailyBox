package com.dailybox.management.presentation.route.screentab.inventoryScreen.model

sealed class TabData {
    data class WithProduct(
        val productNameAndVolume: String,
        val unitPrice: String,
        val casePrice: String,
        val quantityPerCase: Int
    ) : TabData()

    data class WithStock(
        val name: String,
        val stockAvailable: Int
    ) : TabData()
}
