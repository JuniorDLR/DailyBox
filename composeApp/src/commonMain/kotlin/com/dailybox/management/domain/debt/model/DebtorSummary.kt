package com.dailybox.management.domain.debt.model

data class DebtorSummary(
    val idDebtor: Long,
    val firstName: String,
    val lastName: String,
    val totalDebt: Double
)
