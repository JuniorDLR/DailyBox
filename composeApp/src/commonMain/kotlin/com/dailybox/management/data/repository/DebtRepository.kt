package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.DebtorDao
import com.dailybox.management.data.entities.DebtorEntity

class DebtRepository(
    private val debtorDao: DebtorDao
) {

    suspend fun addDebtor(debtorEntity: DebtorEntity) {
        debtorDao.addDebtor(debtorEntity = debtorEntity)
    }
}