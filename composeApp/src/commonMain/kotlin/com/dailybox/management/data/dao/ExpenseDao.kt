package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.ExpenseEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

@Dao
interface ExpenseDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addExpense(expenseEntity: ExpenseEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateExpense(expenseEntity: ExpenseEntity)

    @Delete
    suspend fun deleteExpense(expenseEntity: ExpenseEntity)

    @Query(value="DELETE FROM expense WHERE id_expense=:idExpense")
    suspend fun deleteExpenseById(idExpense:Long)

    @Query("SELECT * FROM expense WHERE id_expense = :id")
    suspend fun getExpenseById(id: Long): ExpenseEntity?

    @Query("SELECT * FROM expense ORDER BY movement_date DESC")
    fun getAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT * FROM expense 
        WHERE movement_date >= :fromDate AND movement_date <= :toDate 
        ORDER BY movement_date DESC
    """)
    fun getExpensesByDateRange(fromDate: LocalDateTime, toDate: LocalDateTime): Flow<List<ExpenseEntity>>

    @Query("""
        SELECT * FROM expense 
        WHERE (:fromDate IS NULL OR movement_date >= :fromDate) 
        AND (:toDate IS NULL OR movement_date <= :toDate) 
        ORDER BY movement_date DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getExpensesManualPaged(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        limit: Int,
        offset: Int
    ): List<ExpenseEntity>

    @Query("""
        SELECT SUM(expense_amount) FROM expense 
        WHERE (:fromDate IS NULL OR movement_date >= :fromDate) 
        AND (:toDate IS NULL OR movement_date <= :toDate)
    """)
    fun getTotalExpensesAmount(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): Flow<Double?>

    @Query("""
        SELECT * FROM expense 
        WHERE (:fromDate IS NULL OR movement_date >= :fromDate) 
        AND (:toDate IS NULL OR movement_date <= :toDate) 
        ORDER BY movement_date DESC
    """)
    fun getExpensesPagingSource(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?
    ): androidx.paging.PagingSource<Int, ExpenseEntity>
}