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
import com.dailybox.management.domain.debt.model.DebtUI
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
        IFNULL(SUM(CASE 
            WHEN s.is_credit = 1 AND s.is_paid = 0 THEN s.total_sale 
            ELSE 0 
        END), 0) AS totalDebt,
        COUNT(CASE 
            WHEN s.is_credit = 1 AND s.is_paid = 0 THEN 1 
            ELSE NULL 
        END) AS activeDebts,
        IFNULL(SUM(CASE 
            WHEN b.isEnable = 1 THEN b.amount 
            ELSE 0 
        END), 0) AS containerDebts
    FROM debtor d
    LEFT JOIN sales s ON d.id_debtor = s.id_debtor
    LEFT JOIN base_of_debt b ON d.id_debtor = b.id_debtor
    GROUP BY d.id_debtor
    ORDER BY MAX(s.sale_date) DESC
    """
    )
    fun getDebt(): Flow<List<DebtUI>>

    @Transaction
    @Query("SELECT * FROM debtor WHERE id_debtor=:idDebtor")
    fun getDebtorsWithSales(idDebtor: Long): Flow<List<DebtorWithSales>>

}