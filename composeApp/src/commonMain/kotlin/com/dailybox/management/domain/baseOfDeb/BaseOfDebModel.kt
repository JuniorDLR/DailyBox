package com.dailybox.management.domain.baseOfDeb


import com.dailybox.management.data.entities.BaseOfDebtEntity
import kotlinx.datetime.LocalDateTime

data class BaseOfDebModel(
    val id: Long,
    val idDebtor: Long,
    val idProduct: Long,
    val amount: Int,
    val debtDate: LocalDateTime,
    val isPending: Boolean
)

fun BaseOfDebModel.toDomain(): BaseOfDebtEntity {
    return BaseOfDebtEntity(
        id = id,
        idDebtor = idDebtor,
        idProduct = idProduct,
        amount = amount,
        debtDate = debtDate,
        isPending = isPending
    )
}
