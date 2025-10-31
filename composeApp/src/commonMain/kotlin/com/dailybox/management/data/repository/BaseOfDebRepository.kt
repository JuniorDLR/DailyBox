package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.BaseOfDebtDao
import com.dailybox.management.data.entities.BaseOfDebtEntity

class BaseOfDebRepository(
    private val baseOfDebtDao: BaseOfDebtDao
) {

    suspend fun addBaseOfDebt(baseOfDebtEntity: BaseOfDebtEntity) = baseOfDebtDao.addBaseOfDebt(
        baseOfDebtEntity = baseOfDebtEntity
    )

}