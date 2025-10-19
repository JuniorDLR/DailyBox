package com.dailybox.management.domain.debt


import com.dailybox.management.data.repository.DebtRepository
import com.dailybox.management.domain.debt.model.DebtModel

class DebtUseCase(
    private val debtRepository: DebtRepository
) {

    suspend fun addDebtor(debtModel: DebtModel) {
        debtRepository.addDebtor(debtorEntity = debtModel.toDomain())
    }
}