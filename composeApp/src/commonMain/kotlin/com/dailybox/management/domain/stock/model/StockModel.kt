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

fun StockModel.toDomain(): StockEntity {
    return StockEntity(
        id = idStock,
        idProduct = idProduct,
        quantityUnitPerBox = quantityUnitPerBox,
        purchaseDate = purchaseDate,
        totalPurchasePrice = totalPurchasePrice
    )
}


