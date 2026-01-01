package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.ExpenseDao
import com.dailybox.management.data.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

class ExpenseRepository(
    private val expenseDao: ExpenseDao
) {
    suspend fun addExpense(expense: ExpenseEntity) {
        expenseDao.addExpense(expense)
    }

    suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }

    fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseDao.getAllExpenses()
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    suspend fun deleteExpenseById(idExpense: Long) {
        expenseDao.deleteExpenseById(idExpense)
    }

    suspend fun getExpensesManualPaged(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        limit: Int,
        offset: Int
    ): List<ExpenseEntity> {
        return expenseDao.getExpensesManualPaged(fromDate, toDate, limit, offset)
    }

    fun getExpensesByDateRange(
        fromDate: LocalDateTime,
        toDate: LocalDateTime
    ): Flow<List<ExpenseEntity>> {
        return expenseDao.getExpensesByDateRange(fromDate, toDate)
    }

    fun getTotalExpensesAmount(fromDate: LocalDateTime?, toDate: LocalDateTime?): Flow<Double?> {
        return expenseDao.getTotalExpensesAmount(fromDate, toDate)
    }
}
