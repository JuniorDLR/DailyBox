package com.dailybox.management.domain.debt.model

import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class DebtDetailModel(
    val detailId: Long?,
    val idSale: Long?,
    val productName: String?,
    val productMeasure: String?,
    val quantity: Int?,
    val saleDate: LocalDateTime?,
    val total: Double?,
    val isPaid: Boolean?
)
