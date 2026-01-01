package com.dailybox.management.data.models

import kotlinx.datetime.LocalDateTime

data class ContainerDebtDTO(
    val id: Long,
    val amount: Int,
    val debtDate: LocalDateTime,
    val productName: String,
    val productMeasure: String
)
