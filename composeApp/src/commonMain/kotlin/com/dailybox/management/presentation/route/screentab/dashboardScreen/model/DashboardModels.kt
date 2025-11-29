package com.dailybox.management.presentation.route.screentab.dashboardScreen.model

data class DebtorInfo(
    val firstName: String,
    val lastName: String,
    val totalDebt: Double
)

data class ProductSales(
    val productName: String,
    val totalQuantity: Int
)
