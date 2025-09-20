package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "debtor")
data class DebtorEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_debtor")
    val id: Long = 0,
    @ColumnInfo(name = "name")
    val name: String
)
