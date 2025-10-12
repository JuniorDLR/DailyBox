package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "inventory_movement")
data class InventoryMovementEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_inventory_movement")
    val id: Long = 0,
    @ColumnInfo(name = "id_product")
    val idProduct: Long,
    @ColumnInfo(name = "id_sale")
    val idSale: Long? = null,
    @ColumnInfo(name = "movement_type")
    val movementType: String,
    @ColumnInfo(name = "amount")
    val amount: Int,
    @ColumnInfo(name = "movement_date")
    val movementDate: LocalDateTime,
    @ColumnInfo(name = "total")
    val total: Double,
    @ColumnInfo(name = "description")
    val description: String

)
