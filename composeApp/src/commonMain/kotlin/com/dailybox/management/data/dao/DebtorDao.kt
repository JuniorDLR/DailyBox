package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.domain.debt.model.DebtorSummary
import com.dailybox.management.data.relations.DebtorWithSales
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

@Dao
interface DebtorDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addDebtor(debtorEntity: DebtorEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateDebtor(debtorEntity: DebtorEntity)

    @Delete
    suspend fun deleteDebtor(debtorEntity: DebtorEntity)

    @Query(value = "DELETE FROM debtor WHERE id_debtor=:debtorId")
    suspend fun deleteDebtorById(debtorId: Long)

    @Query("UPDATE debtor SET last_sale_date = :date WHERE id_debtor = :idDebtor")
    suspend fun updateLastSaleDate(idDebtor: Long, date: LocalDateTime)


    @Transaction
    @Query("SELECT * FROM debtor ORDER BY first_name ASC")
    fun getDebt(): Flow<List<DebtorWithSales>>

    @Transaction
    @Query("SELECT * FROM debtor WHERE id_debtor=:idDebtor")
    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>>

    @Transaction
    @Query("SELECT * FROM debtor ORDER BY last_sale_date DESC")
    fun getDebtorsByRecency(): Flow<List<DebtorWithSales>>

    @Query(
        """
    SELECT * FROM debtor
    WHERE :fullName IS NULL
       OR TRIM(:fullName) = ''
       OR first_name LIKE '%' || :fullName || '%'
       OR last_name LIKE '%' || :fullName || '%'
    ORDER BY first_name ASC
"""
    )
    fun searchDebtorsByFullName(fullName: String?): Flow<List<DebtorEntity>>

    @Query(
        """
    SELECT id_debtor 
    FROM debtor 
    WHERE LOWER(first_name) LIKE '%' || LOWER(:firstName) || '%' 
      AND LOWER(last_name) LIKE '%' || LOWER(:lastName) || '%' 
    LIMIT 1
"""
    )
    suspend fun getIdByFullName(firstName: String, lastName: String): Long?

    @Query(
        """
        SELECT 
            d.id_debtor as idDebtor,
            d.first_name as firstName,
            d.last_name as lastName,
            SUM(s.total_sale) as totalDebt
        FROM sales s
        JOIN debtor d ON s.id_debtor = d.id_debtor
        WHERE s.is_paid = 0 AND s.is_credit = 1
        GROUP BY d.id_debtor
        ORDER BY totalDebt DESC
        LIMIT 3
    """
    )
    fun getTopDebtors(): Flow<List<DebtorSummary>>

}