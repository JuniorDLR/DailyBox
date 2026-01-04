package com.dailybox.management.domain.expense

import androidx.paging.Pager
import androidx.paging.PagingConfig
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

    suspend fun getExpenseById(id: Long): ExpenseEntity? {
        return expenseRepository.getExpenseById(id)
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

    fun getExpensesPager(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Pager<Int, ExpenseEntity> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                enablePlaceholders = false,
                prefetchDistance = 5
            ),
            pagingSourceFactory = {
                expenseRepository.getExpensesPagingSource(fromDate, toDate)
            }
        )
    }
}
