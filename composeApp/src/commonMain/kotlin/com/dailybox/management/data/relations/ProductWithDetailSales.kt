package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.SalesDetailEntity


data class ProductWithDetailSales(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "id_product",
        entityColumn = "id_product"
    )
    val salesDetails: List<SalesDetailEntity>
)
