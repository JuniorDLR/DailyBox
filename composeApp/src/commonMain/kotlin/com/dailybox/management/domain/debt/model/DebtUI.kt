package com.dailybox.management.domain.debt.model

data class DebtUI(
    val idDebt: Long,
    val firstName: String,
    val lastName: String,
    val totalDebt: Double,
    val activeDebts: Int,
    val containerDebts: Int
)
