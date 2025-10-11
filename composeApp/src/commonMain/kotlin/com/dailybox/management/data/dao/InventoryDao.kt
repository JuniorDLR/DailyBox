package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    @Transaction
    @Query("SELECT * FROM products")
    fun getProductWithUnit(): Flow<List<ProductWithUnits>>

    @Transaction
    @Query("SELECT * FROM products")
    fun getProductWithStocks(): Flow<List<ProductWithStock>>

    @Query("SELECT * FROM products WHERE id_product = :idProduct")
    suspend fun getProductById(idProduct: Long): ProductWithUnits?

    @Transaction
    @Query("SELECT * FROM products WHERE id_product = (SELECT id_product FROM stocks WHERE id_stock = :idStock)")
    suspend fun getStockById(idStock: Long): ProductWithStock?


}