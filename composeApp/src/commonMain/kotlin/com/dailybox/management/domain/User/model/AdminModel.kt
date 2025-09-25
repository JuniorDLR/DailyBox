package com.dailybox.management.domain.user.model

import com.dailybox.management.data.entities.AdminEntity

data class AdminModel(
    val userName: String,
    val passwordHash: String
)

object AdminMapper {
    fun toDomain(adminEntity: AdminEntity): AdminModel {
        return AdminModel(
            userName = adminEntity.username,
            passwordHash = adminEntity.passwordHash
        )
    }

    fun toEntity(adminModel: AdminModel): AdminEntity {
        return AdminEntity(
            username = adminModel.userName,
            passwordHash = adminModel.passwordHash
        )
    }

}