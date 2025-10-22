package com.dailybox.management.domain.debt.model

data class DebtUI(
    val firstName: String,
    val lastName: String,
    val totalDebt: Double,
    val activeDebts: Int
)
