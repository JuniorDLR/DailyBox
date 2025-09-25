package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.AdminDao
import com.dailybox.management.data.entities.AdminEntity


class AdminRepository(
    val adminDao: AdminDao
) {

    suspend fun insertAdmin(adminEntity: AdminEntity) {
        adminDao.insertAdmin(adminEntity = adminEntity)
    }

    suspend fun updateAdmin(adminEntity: AdminEntity) {
        adminDao.updateAdmin(adminEntity = adminEntity)
    }

    suspend fun getAdmin(): AdminEntity? = adminDao.getAdmin()
}