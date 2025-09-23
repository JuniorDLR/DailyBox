package com.dailybox.management.data.dao.product

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.DebtorEntity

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
}