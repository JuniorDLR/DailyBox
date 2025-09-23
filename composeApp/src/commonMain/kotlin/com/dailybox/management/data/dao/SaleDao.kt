package com.dailybox.management.data.dao.product

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.SalesEntity

@Dao
interface SaleDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addSale(salesEntity: SalesEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateSale(salesEntity: SalesEntity)

    @Delete
    suspend fun deleteSale(salesEntity: SalesEntity)

    @Query(value = "DELETE FROM sales WHERE id_sale =:idSale")
    suspend fun deleteSaleById(idSale: Long)
}