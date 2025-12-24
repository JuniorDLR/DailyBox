package com.dailybox.management.presentation.route.screentab.debtScreen.model

data class DebtItem(
    val detailId: Long,
    val saleId: Long,
    val product: String,
    val quantity: Int,
    val date: String,
    val total: Double)