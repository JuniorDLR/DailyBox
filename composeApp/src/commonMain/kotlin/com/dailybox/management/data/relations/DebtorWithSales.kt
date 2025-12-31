package com.dailybox.management.data.relations

import androidx.room.Embedded
import androidx.room.Relation
import com.dailybox.management.data.entities.BaseOfDebtEntity
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.entities.SalesEntity

data class DebtorWithSales(
    @Embedded
    val debtor: DebtorEntity,
    @Relation(
        parentColumn = "id_debtor",
        entityColumn = "id_debtor"
    )
    val sales: List<SalesEntity>,
    @Relation(
        parentColumn = "id_debtor",
        entityColumn = "id_debtor"
    )
    val baseDebts: List<BaseOfDebtEntity> = emptyList()
)
