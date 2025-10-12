package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "stocks")
data class StockEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_stock") val idStock: Long = 0,
    @ColumnInfo(name = "id_product") val idProduct: Long,
    @ColumnInfo(name = "quantity_unit_per_box") val quantityUnitPerBox: Int,
    @ColumnInfo(name = "purchase_date") val purchaseDate: LocalDateTime,
    @ColumnInfo(name = "total_purchase_price") val totalPurchasePrice: Double
)
