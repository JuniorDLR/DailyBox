package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.LocalDateTime

@Entity(
    tableName = "expense",
    indices = [Index(value = ["description"], unique = true)]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_expense") val id: Long = 0,
    @ColumnInfo(name = "description", collate = ColumnInfo.NOCASE) val description: String,
    @ColumnInfo(name = "movement_date") val movementDate: LocalDateTime,
    @ColumnInfo(name = "expense_amount") val expenseAmount: Double
)
