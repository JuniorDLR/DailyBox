package com.dailybox.management.data.repository

import com.dailybox.management.data.dao.ExpenseDao
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.repository.ExpenseRepository
import kotlinx.coroutines.flow.Flow

class ExpenseRepositoryImpl(
    private val expenseDao: ExpenseDao
) : ExpenseRepository {
    override suspend fun addExpense(expense: ExpenseEntity) {
        expenseDao.addExpense(expense)
    }

    override suspend fun updateExpense(expense: ExpenseEntity) {
        expenseDao.updateExpense(expense)
    }

    override fun getAllExpenses(): Flow<List<ExpenseEntity>> {
        return expenseDao.getAllExpenses()
    }

    override suspend fun deleteExpense(expense: ExpenseEntity) {
        expenseDao.deleteExpense(expense)
    }

    override suspend fun deleteExpenseById(idExpense: Long) {
        expenseDao.deleteExpenseById(idExpense)
    }
}
