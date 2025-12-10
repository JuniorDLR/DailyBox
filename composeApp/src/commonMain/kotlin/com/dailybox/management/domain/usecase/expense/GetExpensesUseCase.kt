package com.dailybox.management.domain.usecase.expense

import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow

class GetExpensesUseCase(
    private val expenseRepository: ExpenseRepository
) {
    operator fun invoke(): Flow<List<ExpenseEntity>> {
        return expenseRepository.getAllExpenses()
    }
}
