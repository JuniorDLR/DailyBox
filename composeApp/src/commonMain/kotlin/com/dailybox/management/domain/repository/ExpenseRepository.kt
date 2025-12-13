package com.dailybox.management.domain.repository

import com.dailybox.management.data.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow

interface ExpenseRepository {
    suspend fun addExpense(expense: ExpenseEntity)
    suspend fun updateExpense(expense: ExpenseEntity)
    fun getAllExpenses(): Flow<List<ExpenseEntity>>
    suspend fun deleteExpense(expense: ExpenseEntity)
    suspend fun deleteExpenseById(idExpense: Long)
}
