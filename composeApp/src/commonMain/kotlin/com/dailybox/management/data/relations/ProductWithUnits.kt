package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.UnitEntity

data class ProductWithUnits(
    @Embedded val product: ProductEntity,
    @Relation(
        parentColumn = "id_product",
        entityColumn = "id_product"
    )
    val units: List<UnitEntity>
)
