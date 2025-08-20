package com.dailybox.management.ui.route.screentab.debtScreen


data class DebtItem(
    val product: String,
    val quantity: Int,
    val date: String,
    val total: Double,
    val status: String
)