package com.dailybox.management.domain.saleDetail

import com.dailybox.management.data.entities.SalesDetailEntity

data class SalesDetailModel(
    val id: Long,
    val idSale: Long,
    val idProduct: Long,
    val idUnit: Long,
    val quantity: Int,
    val unitPrice: Double,
    val total: Double
)

fun List<SalesDetailModel>.toEntityList(): List<SalesDetailEntity> {
    return this.map { model ->
        SalesDetailEntity(
            id = model.id,
            idSale = model.idSale,
            idProduct = model.idProduct,
            idUnit = model.idUnit,
            quantity = model.quantity,
            unitPrice = model.unitPrice,
            total = model.total
        )
    }
}
