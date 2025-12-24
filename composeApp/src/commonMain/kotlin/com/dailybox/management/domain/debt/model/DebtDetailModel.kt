package com.dailybox.management.domain.debt.model

import kotlinx.serialization.Serializable

@Serializable
data class DebtDetailModel(
    val detailId: Long?,
    val idSale: Long?,
    val productName: String?,
    val productMeasure: String?,
    val quantity: Int?,
    val saleDate: Long?,
    val total: Double?,
    val isPaid: Boolean?
)
