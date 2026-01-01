package com.dailybox.management.domain.stock.model

import com.dailybox.management.data.entities.StockEntity
import kotlinx.datetime.LocalDateTime

data class StockModel(
    val idStock: Long,
    val idProduct: Long,
    val quantityUnitPerBox: Int,
    val purchaseDate: LocalDateTime,
    val totalPurchasePrice: Double,
)

data class ProductNameMeasure(
    val name: String,
    val measure: String
)

fun StockModel.toEntity(): StockEntity {
    return StockEntity(
        idStock = idStock,
        idProduct = idProduct,
        quantityUnitPerBox = quantityUnitPerBox,
        purchaseDate = purchaseDate,
        totalPurchasePrice = totalPurchasePrice
    )
}

fun StockEntity.toModel(): StockModel {
    return StockModel(
        idStock = idStock,
        idProduct = idProduct,
        quantityUnitPerBox = quantityUnitPerBox,
        purchaseDate = purchaseDate,
        totalPurchasePrice = totalPurchasePrice
    )
}


