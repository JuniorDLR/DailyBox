package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.SalesDetailEntity
import com.dailybox.management.data.entities.SalesEntity

data class SalesWithDetailSales(
    @Embedded
    val sales: SalesEntity,
    @Relation(
        parentColumn = "id_sale",
        entityColumn = "id_sale"
    )
    val detail: List<SalesDetailEntity>
)

