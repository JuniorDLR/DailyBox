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
        debtRepository.addDebtor(debtorEntity = debtModel.toDomain())

    suspend fun updateDebtor(debtModel: DebtModel) =
        debtRepository.updateDebtor(debtorEntity = debtModel.toDomain())

    fun getDebt(): Flow<List<DebtUI>> = debtRepository.getDebt()

    
    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>> {
        return debtRepository.getDebtorsWithSales(idDebtor = idDebtor)
    }

    fun getDebtDetails(debtorId: Long): Flow<List<DebtDetailModel>> =
        salesRepository.getDebtDetails(debtorId)

    suspend fun markSaleAsPaid(saleId: Long) {
        salesRepository.markSaleAsPaid(saleId)
    }

    suspend fun payDebtDetail(detailId: Long, saleId: Long) {
        salesRepository.payDebtDetail(detailId, saleId)
    }

    suspend fun markAllDebtsAsPaid(debtorId: Long) {
        salesRepository.markAllDebtsAsPaid(debtorId)
    }

    fun getDebtorsCountWithPendingPayments(): Flow<Int> = salesRepository.getDebtorsCountWithPendingPayments()

    fun getTopDebtors(): Flow<List<com.dailybox.management.domain.debt.model.DebtorSummary>> = salesRepository.getTopDebtors()
}
