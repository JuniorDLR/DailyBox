package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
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

    @Query(value = "DELETE FROM stocks WHERE id_stock=:idStock")
    suspend fun deleteStockById(idStock: Long)

    @Transaction
    suspend fun insertProductWithStock(stockEntity: StockEntity) {
        addStock(stockEntity = stockEntity)
    }

    @Query("SELECT id_product FROM products WHERE name = :name AND measure = :measure LIMIT 1")
    suspend fun getIdProductById(name: String, measure: String): Long?

    @Query("SELECT SUM(quantity_unit_per_box) FROM stocks WHERE id_product=:idProduct")
    suspend fun getTotalStockForProduct(idProduct: Long): Int?


}