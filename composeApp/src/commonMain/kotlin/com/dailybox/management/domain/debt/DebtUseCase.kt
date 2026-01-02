package com.dailybox.management.domain.debt


import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.data.repository.DebtRepository
import com.dailybox.management.domain.debt.model.DebtModel
import com.dailybox.management.domain.debt.model.DebtUI
import kotlinx.coroutines.flow.Flow


import com.dailybox.management.domain.debt.model.DebtDetailModel
import com.dailybox.management.data.repository.SalesRepository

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
}
