package com.dailybox.management.data.dao.product

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.StockEntity

@Dao
interface StockDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addStock(stockEntity: StockEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateStock(stockEntity: StockEntity)

    @Delete
    suspend fun deleteStock(stockEntity: StockEntity)

    @Query(value = "DELETE FROM stock WHERE id_stock=:idStock")
    suspend fun deleteStockById(idStock: Long)
}