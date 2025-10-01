package com.dailybox.management.domain.unit.model

import com.dailybox.management.data.entities.UnitEntity

data class UnitModel(
    val idUnit: Long,
    val idProduct: Long,
    val unitType: String,
    val quantityUnits: Int,
    val sellingPrice: Double
)

fun UnitModel.toEntity(): UnitEntity {
    return UnitEntity(
        idUnit = idUnit,
        idProduct = idProduct,
        unitType = unitType,
        quantityUnits = quantityUnits,
        sellingPrice = sellingPrice
    )
}