package com.dailybox.management.domain.sale

import com.dailybox.management.data.entities.SalesEntity
import kotlinx.datetime.LocalDateTime

data class SaleModel(
    val id: Long,
    val totalSale: Double,
    val saleDate: LocalDateTime,
    val isCredit: Boolean,
    val isPaid: Boolean,
    val idDebtor: Long? = null
)


fun SaleModel.toEntity(): SalesEntity{
    return SalesEntity(
        id = id,
        totalSale = totalSale,
        saleDate = saleDate,
        isCredit = isCredit,
        isPaid = isPaid,
        idDebtor = idDebtor
    )
}
