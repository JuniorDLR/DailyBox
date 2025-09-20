package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "units")
data class UnitEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_unit")
    val idUnit: Long = 0,
    @ColumnInfo(name = "id_product")
    val idProduct: Long,
    @ColumnInfo(name = "unit_type")
    val unitType: String,
    @ColumnInfo(name = "quantity_units")
    val quantityUnits: Int,
    @ColumnInfo(name = "selling_price")
    val sellingPrice: Double
)
