package com.dailybox.management.domain.user.usecase


import com.dailybox.management.data.repository.AdminRepository
import com.dailybox.management.domain.user.model.AdminMapper
import com.dailybox.management.domain.user.model.AdminModel


class AdminUseCase(
    val adminRepository: AdminRepository
) {

    suspend fun insertUser(adminModel: AdminModel) {
        val adminEntity = AdminMapper.toEntity(adminModel = adminModel)
        adminRepository.insertAdmin(adminEntity = adminEntity)
    }

    suspend fun updateAdmin(adminModel: AdminModel) {
        val adminEntity = AdminMapper.toEntity(adminModel = adminModel)
        adminRepository.updateAdmin(adminEntity = adminEntity)
    }

    suspend fun getAdmin(): AdminModel? {
        val adminEntity = adminRepository.getAdmin()
        return adminEntity?.let { AdminMapper.toDomain(adminEntity = it) }
    }
}