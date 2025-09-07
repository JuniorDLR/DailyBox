package com.dailybox.management.ui.route.screentab.salesScreen.model


data class SalesUIState(
    val selectedChipSales: SelectedChipSales = SelectedChipSales.ALL,
    val salesType: SalesType = SalesType.CASH
)

enum class SelectedChipSales {
    ALL,
    CASH,
    CREDIT,
    PAID,
}

enum class SalesType {
    CREDIT,
    CASH
}