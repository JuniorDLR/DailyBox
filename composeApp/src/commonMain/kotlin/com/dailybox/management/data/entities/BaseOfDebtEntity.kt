package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(tableName = "base_of_debt")
data class BaseOfDebtEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_base_of_debt")
    val id: Long = 0,
    @ColumnInfo(name = "id_debtor")
    val idDebtor: Long,
    @ColumnInfo(name = "id_product")
    val idProduct: Long,
    @ColumnInfo(name = "amount")
    val amount: Int,
    @ColumnInfo(name = "debt_date")
    val debtDate: LocalDateTime,
    @ColumnInfo(name = "isEnable")
    val isPending: Boolean = true
)
