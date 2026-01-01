package com.dailybox.management.domain.debt.model

import com.dailybox.management.data.entities.DebtorEntity


data class DebtModel(
    val id: Long,
    val firstName: String,
    val lastName: String
) {
    fun toEntity(): DebtorEntity {
        return DebtorEntity(
            id = id,
            firstName = firstName,
            lastName = lastName
        )
    }
}


