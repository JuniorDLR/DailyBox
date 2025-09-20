package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sales_detail")
data class SalesDetailEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "id_sale")
    val idSale: Long,
    @ColumnInfo(name = "id_product")
    val idProduct: Long,
    @ColumnInfo(name = "id_unit")
    val idUnit: Long,
    @ColumnInfo(name = "quantity")
    val quantity: Int,
    @ColumnInfo(name = "unit_price")
    val unitPrice: Double,
    @ColumnInfo(name = "subtotal")
    val subtotal: Double
)
