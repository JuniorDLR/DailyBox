package com.dailybox.management.data.model

import androidx.room.ColumnInfo

data class DebtorOverviewData(
    @ColumnInfo(name = "idDebt") val idDebt: Long,
    @ColumnInfo(name = "firstName") val firstName: String,
    @ColumnInfo(name = "lastName") val lastName: String,
    @ColumnInfo(name = "totalDebt") val totalDebt: Double,
    @ColumnInfo(name = "activeDebts") val activeDebts: Int,
    @ColumnInfo(name = "containerDebts") val containerDebts: Int
)
