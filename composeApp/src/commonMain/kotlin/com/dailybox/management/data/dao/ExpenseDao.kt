package com.dailybox.management.data.dao.product

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.ExpenseEntity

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
}