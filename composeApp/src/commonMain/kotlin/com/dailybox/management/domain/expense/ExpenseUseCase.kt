package com.dailybox.management.domain.expense

import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.repository.ExpenseRepository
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

    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseRepository.getAllExpenses()
    }

    fun getExpensesByDateRange(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<List<ExpenseEntity>> {
        return expenseRepository.getExpensesByDateRange(fromDate, toDate)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseRepository.deleteExpense(expense)
    }

    suspend fun deleteExpenseById(idExpense: Long) {
        expenseRepository.deleteExpenseById(idExpense)
    }
}
