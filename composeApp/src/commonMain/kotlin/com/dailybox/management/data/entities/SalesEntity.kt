package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime


@Entity(tableName = "sales")
data class SalesEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_sale")
    val id: Long = 0,
    @ColumnInfo(name = "total_sale")
    val totalSale: Double,
    @ColumnInfo(name = "sale_date")
    val saleDate: LocalDateTime,
    @ColumnInfo(name = "is_credit")
    val isCredit: Boolean,
    @ColumnInfo(name = "is_paid")
    val isPaid: Boolean,
    @ColumnInfo(name = "id_debtor")
    val idDebtor: Long? = null
)
