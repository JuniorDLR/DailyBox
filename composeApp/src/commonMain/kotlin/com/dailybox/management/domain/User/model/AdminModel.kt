package com.dailybox.management.domain.user.model

import com.dailybox.management.data.entities.AdminEntity

data class AdminModel(
    val id: Long = 0,
    val userName: String,
    val passwordHash: String
)

object AdminMapper {
    fun toDomain(adminEntity: AdminEntity): AdminModel {
        return AdminModel(
            id = adminEntity.id,
            userName = adminEntity.username,
            passwordHash = adminEntity.passwordHash
        )
    }

    fun toEntity(adminModel: AdminModel): AdminEntity {
        return AdminEntity(
            id = adminModel.id,
            username = adminModel.userName,
            passwordHash = adminModel.passwordHash
        )
    }

}