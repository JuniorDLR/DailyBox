package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "debtor",
    indices = [Index(value = ["name"], unique = true)]
)
data class DebtorEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_debtor") val id: Long = 0,
    @ColumnInfo(name = "name", collate = ColumnInfo.NOCASE) val name: String
)
