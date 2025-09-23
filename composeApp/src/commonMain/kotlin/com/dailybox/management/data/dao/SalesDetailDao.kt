package com.dailybox.management.data.dao.product

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.SalesDetailEntity

@Dao
interface SalesDetailDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addSalesDetail(salesDetailEntity: SalesDetailEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateSalesDetail(salesDetailEntity: SalesDetailEntity)

    @Delete
    suspend fun deleteSalesDetail(salesDetailEntity: SalesDetailEntity)

    @Query(value = "DELETE FROM sales_detail WHERE id_sale=:idSale")
    suspend fun deleteSalesById(idSale: Long)
}