package com.dailybox.management.data.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id_product")
    val idProduct: Long = 0,
    @ColumnInfo(name = "name")
    val name: String,
    @ColumnInfo(name = "measure")
    val measure: String,
)
