package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.BaseOfDebtEntity

@Dao
interface BaseOfDebtDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addBaseOfDebt(baseOfDebtEntity: BaseOfDebtEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateBaseOfDebt(baseOfDebtEntity: BaseOfDebtEntity)

    @Delete
    suspend fun deleteBaseOfDebt(baseOfDebtEntity: BaseOfDebtEntity)

    @Query("DELETE FROM base_of_debt WHERE id_product =:productId")
    suspend fun deleteBaseOfDebtByProductId(productId: Long): Int
}