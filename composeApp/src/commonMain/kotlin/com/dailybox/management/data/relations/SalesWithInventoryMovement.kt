package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.entities.SalesEntity

data class SalesWithInventoryMovement(
    @Embedded
    val sales: SalesEntity,
    @Relation(
        parentColumn = "id_sale",
        entityColumn = "id_sale"
    )
    val inventoryMovement: List<InventoryMovementEntity>

)
