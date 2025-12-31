package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.DebtorDao
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.domain.debt.model.DebtUI
import kotlinx.coroutines.flow.Flow

import kotlinx.coroutines.flow.map

class DebtRepository(
    private val debtorDao: DebtorDao
) {

    suspend fun addDebtor(debtorEntity: DebtorEntity) =
        debtorDao.addDebtor(debtorEntity = debtorEntity)

    suspend fun updateDebtor(debtorEntity: DebtorEntity) =
        debtorDao.updateDebtor(debtorEntity = debtorEntity)

    fun getDebt(): Flow<List<DebtUI>> = debtorDao.getDebt().map { list ->
        list.map { data ->
            DebtUI(
                idDebt = data.idDebt,
                firstName = data.firstName,
                lastName = data.lastName,
                totalDebt = data.totalDebt,
                activeDebts = data.activeDebts,
                containerDebts = data.containerDebts
            )
        }
    }

    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>> =
        debtorDao.getDebtorsWithSales(idDebtor = idDebtor)
}