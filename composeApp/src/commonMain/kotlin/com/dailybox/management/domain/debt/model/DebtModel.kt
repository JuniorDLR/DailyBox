package com.dailybox.management.domain.debt.model

import com.dailybox.management.data.entities.DebtorEntity


data class DebtModel(
    val id: Long,
    val firstName: String,
    val lastName: String
) {
    fun toDomain(): DebtorEntity {
        return DebtorEntity(
            id = id,
            firstName = firstName,
            lastName = lastName
        )
    }
}


