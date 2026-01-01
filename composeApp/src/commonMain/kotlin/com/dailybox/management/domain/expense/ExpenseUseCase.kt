package com.dailybox.management.domain.expense

import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.data.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

class ExpenseUseCase(
    private val expenseRepository: ExpenseRepository
) {
    suspend fun addExpense(expense: ExpenseEntity) {
        expenseRepository.addExpense(expense)
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseRepository.updateExpense(expense)
    }


    suspend fun getExpensesManualPaged(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        limit: Int,
        offset: Int
    ): List<ExpenseEntity> {
        return expenseRepository.getExpensesManualPaged(fromDate, toDate, limit, offset)
    }

    fun getExpensesByDateRange(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<List<ExpenseEntity>> {
        return expenseRepository.getExpensesByDateRange(fromDate, toDate)
    }

    fun getTotalExpensesAmount(fromDate: LocalDateTime?, toDate: LocalDateTime?): Flow<Double?> {
        return expenseRepository.getTotalExpensesAmount(fromDate, toDate)
    }
}
