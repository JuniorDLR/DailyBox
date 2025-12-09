package com.dailybox.management.presentation.route.screentab.debtScreen.model

data class DebtItem(
    val product: String,
    val quantity: Int,
    val date: String,
    val total: Double)