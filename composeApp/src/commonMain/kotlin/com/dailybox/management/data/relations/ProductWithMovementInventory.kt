package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.SalesEntity


data class ProductWithMovements(
    @Embedded
    val product: ProductEntity,

    @Relation(
        parentColumn = "id_product",
        entityColumn = "id_product"
    )
    val movements: List<InventoryMovementEntity>
)

data class MovementWithProductAndSale(
    @Embedded
    val movement: InventoryMovementEntity,

    @Relation(
        parentColumn = "id_product",
        entityColumn = "id_product"
    )
    val product: ProductEntity,

    @Relation(
        parentColumn = "id_sale",
        entityColumn = "id_sale"
    )
    val sale: SalesEntity
)
