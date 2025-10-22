package com.dailybox.management.domain.debt


import com.dailybox.management.data.repository.DebtRepository
import com.dailybox.management.domain.debt.model.DebtModel
import com.dailybox.management.domain.debt.model.DebtUI
import kotlinx.coroutines.flow.Flow

class DebtUseCase(
    private val debtRepository: DebtRepository
) {

    suspend fun addDebtor(debtModel: DebtModel) = debtRepository.addDebtor(debtorEntity = debtModel.toDomain())

    fun getDebt(): Flow<List<DebtUI>> = debtRepository.getDebt()
}