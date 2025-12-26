package com.dailybox.management.data.relations

import androidx.room.Embedded
import com.dailybox.management.data.entities.SalesDetailEntity

data class DetailWithProduct(
    @Embedded val detail: SalesDetailEntity,
    val productName: String,
    val productMeasure: String,
    val unitType: String
)
