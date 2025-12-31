package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.data.model.DebtorOverviewData
import com.dailybox.management.domain.debt.model.DebtorSummary
import kotlinx.coroutines.flow.Flow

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


    @Query(
        """
    SELECT 
        d.id_debtor AS idDebt,
        d.first_name AS firstName,
        d.last_name AS lastName,
        COALESCE((SELECT SUM(s.total_sale) FROM sales s WHERE s.id_debtor = d.id_debtor AND s.is_credit = 1 AND s.is_paid = 0), 0) AS totalDebt,
        (SELECT COUNT(*) FROM sales s WHERE s.id_debtor = d.id_debtor AND s.is_credit = 1 AND s.is_paid = 0) AS activeDebts,
        COALESCE((SELECT SUM(b.amount) FROM base_of_debt b WHERE b.id_debtor = d.id_debtor AND b.isEnable = 1), 0) AS containerDebts
    FROM debtor d
    ORDER BY (SELECT MAX(sale_date) FROM sales s WHERE s.id_debtor = d.id_debtor) DESC
    """
    )
    fun getDebt(): Flow<List<DebtorOverviewData>>

    @Transaction
    @Query("SELECT * FROM debtor WHERE id_debtor=:idDebtor")
    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>>

    @Query(
        """
    SELECT * FROM debtor
    WHERE :fullName IS NULL
       OR TRIM(:fullName) = ''
       OR (first_name || ' ' || last_name) LIKE '%' || :fullName || '%'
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