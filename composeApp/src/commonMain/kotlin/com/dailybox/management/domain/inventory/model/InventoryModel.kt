package com.dailybox.management.domain.inventory.model

import com.dailybox.management.data.entities.InventoryMovementEntity
import kotlinx.datetime.LocalDateTime

data class InventoryMovementModel(
    val id: Long,
    val idProduct: Long,
    val idSale: Long? = null,
    val movementType: String,
    val amount: Int,
    val movementDate: LocalDateTime,
    val total: Double,
    val description: String
)

fun InventoryMovementModel.toDomain(): InventoryMovementEntity{
    return InventoryMovementEntity(
        id = id,
        idProduct = idProduct,
        idSale = idSale,
        movementType = movementType,
        amount = amount,
        movementDate = movementDate,
        total = total,
        description = description
    )
}
