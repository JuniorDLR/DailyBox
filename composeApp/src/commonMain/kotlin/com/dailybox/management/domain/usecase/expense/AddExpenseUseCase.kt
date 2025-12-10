package com.dailybox.management.domain.usecase.expense

import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.repository.ExpenseRepository

class AddExpenseUseCase(
    private val expenseRepository: ExpenseRepository
) {
    suspend operator fun invoke(expense: ExpenseEntity) {
        expenseRepository.addExpense(expense)
    }
}
