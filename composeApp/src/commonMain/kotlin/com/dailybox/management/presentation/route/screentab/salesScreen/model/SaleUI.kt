package com.dailybox.management.presentation.route.screentab.salesScreen.model

data class DebtorSaleDetail(
    val clientName: String,
    val saleDate: String?,
    val total: Double?,
    val isCredit: Boolean,
    val isPaid: Boolean
)
