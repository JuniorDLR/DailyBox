package com.dailybox.management.data.relations

import androidx.room.Embedded
import com.dailybox.management.data.entities.SalesEntity

data class SaleWithClient(
    @Embedded val sale: SalesEntity,
    val clientFirstName: String?,
    val clientLastName: String?
)
