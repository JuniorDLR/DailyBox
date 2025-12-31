package com.dailybox.management.data.model

import androidx.room.ColumnInfo
import kotlinx.datetime.LocalDateTime

data class InventoryMovementOverviewData(
    @ColumnInfo(name = "productName") val productName: String,
    @ColumnInfo(name = "productMeasure") val productMeasure: String,
    @ColumnInfo(name = "movementType") val movementType: String,
    @ColumnInfo(name = "amount") val amount: Int,
    @ColumnInfo(name = "movementDate") val movementDate: LocalDateTime,
    @ColumnInfo(name = "total") val total: Double,
    @ColumnInfo(name = "description") val description: String,
    @ColumnInfo(name = "saleId") val saleId: Long?,
    @ColumnInfo(name = "saleTotal") val saleTotal: Double?
)
