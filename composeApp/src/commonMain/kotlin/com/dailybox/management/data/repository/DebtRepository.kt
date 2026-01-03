package com.dailybox.management.data.repository

import androidx.paging.PagingSource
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


    fun getDebtorsByRecency(): Flow<List<DebtUI>> = debtorDao.getDebtorsByRecency()
        .map { list ->
            list.map { it.toDebtUI() }
        }

    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>> =
        debtorDao.getDebtorsWithSales(idDebtor = idDebtor)

    internal fun DebtorWithSales.toDebtUI(): DebtUI {
        val pendingSales = this.sales.filter { it.isCredit && !it.isPaid }
        val totalDebt = pendingSales.sumOf { it.totalSale }
        val activeDebts = pendingSales.size
        val containerDebts = this.baseDebts
            .filter { it.isPending }
            .sumOf { it.amount }

        return DebtUI(
            idDebt = this.debtor.id,
            firstName = this.debtor.firstName,
            lastName = this.debtor.lastName,
            totalDebt = totalDebt,
            activeDebts = activeDebts,
            containerDebts = containerDebts
        )
    }

    suspend fun getDebtorsManualPaged(
        limit: Int,
        offset: Int,
        query: String?,
        sortByRecency: Boolean,
        chipFilter: String
    ): List<DebtUI> {
        return debtorDao.getDebtorsManualPaged(limit, offset, query, sortByRecency, chipFilter)
            .map { it.toDebtUI() }
    }
    fun getDebtorsPagingSource(
        query: String?,
        sortByRecency: Boolean,
        chipFilter: String
    ): PagingSource<Int, DebtorWithSales> {
        return debtorDao.getDebtorsPagingSource(query, sortByRecency, chipFilter)
    }

}