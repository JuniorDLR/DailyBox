package com.dailybox.management.data.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dailybox.management.data.entities.ProductEntity
import com.dailybox.management.data.entities.UnitEntity
import com.dailybox.management.domain.stock.model.ProductNameMeasure
import com.dailybox.management.data.relations.ProductWithUnits

@Dao
interface ProductDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addProduct(productEntity: ProductEntity): Long

    @Insert
    suspend fun insertUnits(units: List<UnitEntity>)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateProduct(productEntity: ProductEntity)

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateUnits(units: List<UnitEntity>)

    @Delete
    suspend fun deleteProduct(productEntity: ProductEntity)

    @Query("DELETE FROM products WHERE id_product =:idProduct")
    suspend fun deleteProductById(idProduct: Long)

    @Query("DELETE FROM units WHERE id_product =:idProduct")
    suspend fun deleteUnitsByProductId(idProduct: Long)

    @Transaction
    suspend fun updateProductWithUnits(
        productId: Long,
        productEntity: ProductEntity,
        units: List<UnitEntity>
    ) {
        updateProduct(productEntity = productEntity)

        deleteUnitsByProductId(idProduct = productId)

        val unitsWithForeignKey = units.map { unitEntity ->
            unitEntity.copy(idUnit = 0, idProduct = productId)
        }
        insertUnits(units = unitsWithForeignKey)
    }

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

    @Query("SELECT name, measure FROM products WHERE id_product=:idProduct")
    suspend fun getProductNameById(idProduct: Long): ProductNameMeasure

    @Query("SELECT id_product FROM products WHERE name = :name AND measure = :measure LIMIT 1")
    suspend fun getIdProductById(name: String, measure: String): Long?

    @Transaction
    @Query("""
        SELECT * FROM products 
        WHERE (:query IS NULL OR name LIKE '%' || :query || '%' OR measure LIKE '%' || :query || '%')
        ORDER BY name ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getProductsManualPaged(
        limit: Int,
        offset: Int,
        query: String?
    ): List<ProductWithUnits>

    @Transaction
    @Query("""
        SELECT * FROM products 
        WHERE (:query IS NULL OR name LIKE '%' || :query || '%' OR measure LIKE '%' || :query || '%')
        ORDER BY name ASC
    """)
    fun getProductsPagingSource(
        query: String?
    ): PagingSource<Int, ProductWithUnits>
}