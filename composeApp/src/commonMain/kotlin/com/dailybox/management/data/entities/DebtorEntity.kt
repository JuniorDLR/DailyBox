package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(
    tableName = "debtor",
    indices = [Index(value = ["first_name", "last_name"], unique = true)]
)
data class DebtorEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_debtor") val id: Long = 0,
    @ColumnInfo(name = "first_name", collate = ColumnInfo.NOCASE) val firstName: String,
    @ColumnInfo(name = "last_name", collate = ColumnInfo.NOCASE) val lastName: String,
    @ColumnInfo(name = "last_sale_date") val lastSaleDate: LocalDateTime? = null
)
