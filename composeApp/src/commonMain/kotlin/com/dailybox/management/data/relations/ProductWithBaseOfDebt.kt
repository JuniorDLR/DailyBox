package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.BaseOfDebtEntity
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.ProductEntity

data class ProductWithBaseOfDebt(
    @Embedded
    val product: ProductEntity,
    @Relation(
        parentColumn = "id_product",
        entityColumn = "id_product"
    )
    val baseOfDebt: List<BaseOfDebtEntity>
)

data class BaseOfDebtWithProductAndDebt(
    @Embedded
    val baseOfDebt: BaseOfDebtEntity,
    @Relation(
        parentColumn = "id_product",
        entityColumn = "id_product"
    )
    val product: ProductEntity,

    @Relation(
        parentColumn = "id_debtor",
        entityColumn = "id_debtor"
    )
    val debtor: DebtorEntity
)
