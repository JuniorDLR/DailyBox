package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.data.relations.ProductWithUnits
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addProduct(productEntity: ProductEntity): Long

    @Insert
    suspend fun insertUnits(units: List<UnitEntity>)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateProduct(productEntity: ProductEntity)

    @Delete
    suspend fun deleteProduct(productEntity: ProductEntity)

    @Query("DELETE FROM products WHERE id_product =:idProduct")
    suspend fun deleteProductById(idProduct: Long)

    @Transaction
    suspend fun insertProductWithUnits(
        product: ProductEntity,
        units: List<UnitEntity>
    ) {
        val newProductId = addProduct(productEntity = product)

        val unitsWithForeignKey = units.map { unitEntity ->
            unitEntity.copy(idProduct = newProductId)
        }

        insertUnits(units = unitsWithForeignKey)
    }

    @Transaction
    @Query("SELECT * FROM products")
    fun getProductWithUnit(): Flow<List<ProductWithUnits>>


}