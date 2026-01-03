package com.dailybox.management.domain.inventory.model

import kotlinx.datetime.LocalDateTime

data class InventoryMovementUI(
    val id: Long,
    val productName: String,
    val productMeasure: String,
    val movementType: String,
    val amount: Int,
    val movementDate: LocalDateTime,
    val total: Double?,
    val description: String,
    val saleId: Long?,
    val saleTotal: Double?
)

