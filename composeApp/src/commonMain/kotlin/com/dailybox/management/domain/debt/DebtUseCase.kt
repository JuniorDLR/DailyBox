package com.dailybox.management.domain.debt


import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.data.repository.DebtRepository
import com.dailybox.management.domain.debt.model.DebtModel
import com.dailybox.management.domain.debt.model.DebtUI
import kotlinx.coroutines.flow.Flow
import com.dailybox.management.data.repository.SalesRepository
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import kotlinx.coroutines.flow.map

class DebtUseCase(
    private val debtRepository: DebtRepository,
    private val salesRepository: SalesRepository
) {


    suspend fun addDebtor(debtModel: DebtModel) =
        debtRepository.addDebtor(debtorEntity = debtModel.toEntity())

    suspend fun updateDebtor(debtModel: DebtModel) =
        debtRepository.updateDebtor(debtorEntity = debtModel.toEntity())

    fun getDebtorsByRecency(): Flow<List<DebtUI>> = debtRepository.getDebtorsByRecency()

    
    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>> {
        return debtRepository.getDebtorsWithSales(idDebtor = idDebtor)
    }

    suspend fun payDebtDetail(detailId: Long, saleId: Long) {
        salesRepository.payDebtDetail(detailId, saleId)
    }

    suspend fun markAllDebtsAsPaid(debtorId: Long) {
        salesRepository.markAllDebtsAsPaid(debtorId)
    }

    fun getDebtorsCountWithPendingPayments(): Flow<Int> = salesRepository.getDebtorsCountWithPendingPayments()

    fun getTopDebtors(): Flow<List<com.dailybox.management.domain.debt.model.DebtorSummary>> = salesRepository.getTopDebtors()

    fun getPendingContainerDebts(debtorId: Long) = salesRepository.getPendingBaseOfDebts(debtorId)

    suspend fun markContainerAsReturned(id: Long) {
        salesRepository.returnBaseOfDebt(id)
    }

    suspend fun getDebtorsManualPaged(
        limit: Int,
        offset: Int,
        query: String?,
        sortByRecency: Boolean,
        chipFilter: String
    ): List<DebtUI> {
        return debtRepository.getDebtorsManualPaged(limit, offset, query, sortByRecency, chipFilter)
    }

    fun getDebtorsPagingFlow(
        query: String?,
        sortByRecency: Boolean,
        chipFilter: String
    ): Flow<PagingData<DebtUI>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = { 
                debtRepository.getDebtorsPagingSource(query, sortByRecency, chipFilter) 
            }
        ).flow.map { pagingData ->
            pagingData.map { debtorWithSales ->
                with(debtRepository) { debtorWithSales.toDebtUI() }
            }
        }
    }
}
