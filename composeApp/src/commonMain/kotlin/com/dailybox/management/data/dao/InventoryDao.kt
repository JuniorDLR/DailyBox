package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import com.dailybox.management.data.relations.ProductWithUnits
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {

    @Transaction
    @Query("SELECT * FROM products")
    fun getProductWithUnit(): Flow<List<ProductWithUnits>>

    @Query("SELECT * FROM products WHERE id_product = :idProduct")
    suspend fun getProductById(idProduct: Long): ProductWithUnits?


}