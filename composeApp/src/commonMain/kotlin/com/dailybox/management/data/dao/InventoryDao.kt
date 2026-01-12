package com.dailybox.management.data.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.entities.StockEntity
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime
import com.dailybox.management.data.relations.InventoryMovementWithDetails

@Dao
interface InventoryDao {


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addStock(stockEntity: StockEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addInventoryMovement(inventoryMovementEntity: InventoryMovementEntity)

    @Transaction
    @Query("SELECT * FROM products")
    fun getProductWithUnit(): Flow<List<ProductWithUnits>>

    @Transaction
    @Query("SELECT * FROM products")
    fun getProductWithStocks(): Flow<List<ProductWithStock>>

    @Transaction
    @Query("SELECT * FROM products WHERE id_product = :idProduct")
    suspend fun getProductById(idProduct: Long): ProductWithUnits?

    @Transaction
    @Query("SELECT * FROM products WHERE id_product = (SELECT id_product FROM stocks WHERE id_stock = :idStock)")
    suspend fun getStockById(idStock: Long): ProductWithStock?

    @Query("SELECT * FROM stocks WHERE id_product = :idProduct")
    suspend fun getStocksByProductId(idProduct: Long): List<StockEntity>

    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateStock(stockEntity: StockEntity)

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
        SELECT p.* FROM products p
        INNER JOIN (
            SELECT id_product, SUM(quantity_unit_per_box) as total_qty 
            FROM stocks 
            GROUP BY id_product
            HAVING total_qty > 0
        ) s ON p.id_product = s.id_product
        WHERE (:query IS NULL OR p.name LIKE '%' || :query || '%' OR p.measure LIKE '%' || :query || '%')
        ORDER BY p.name ASC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getStocksManualPaged(
        limit: Int,
        offset: Int,
        query: String?
    ): List<ProductWithStock>

    @Transaction
    @Query("""
        SELECT p.* FROM products p
        INNER JOIN (
            SELECT id_product, SUM(quantity_unit_per_box) as total_qty 
            FROM stocks 
            GROUP BY id_product
            HAVING total_qty > 0
        ) s ON p.id_product = s.id_product
        WHERE (:query IS NULL OR p.name LIKE '%' || :query || '%' OR p.measure LIKE '%' || :query || '%')
        ORDER BY p.name ASC
    """)
    fun getStocksPagingSource(
        query: String?
    ): PagingSource<Int, ProductWithStock>

    @Transaction
    @Query("""
        SELECT * FROM inventory_movement 
        WHERE (:fromDate IS NULL OR movement_date >= :fromDate)
        AND (:toDate IS NULL OR movement_date <= :toDate)
        AND (:productId IS NULL OR id_product = :productId)
        AND (:movementType IS NULL OR movement_type = :movementType)
        ORDER BY movement_date DESC
        LIMIT :limit OFFSET :offset
    """)
    suspend fun getMovementsManualPaged(
        limit: Int,
        offset: Int,
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): List<InventoryMovementWithDetails>

    @Transaction
    @Query("""
        SELECT * FROM inventory_movement 
        WHERE (:fromDate IS NULL OR movement_date >= :fromDate)
        AND (:toDate IS NULL OR movement_date <= :toDate)
        AND (:productId IS NULL OR id_product = :productId)
        AND (:movementType IS NULL OR movement_type = :movementType)
        ORDER BY movement_date DESC
    """)
    fun getMovementsPagingSource(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): PagingSource<Int, InventoryMovementWithDetails>

    @Transaction
    suspend fun updateStockAndInsertInventoryMovement(
        stockEntity: StockEntity,
        inventoryMovementEntity: InventoryMovementEntity
    ) {
        updateStock(stockEntity = stockEntity)
        addInventoryMovement(inventoryMovementEntity = inventoryMovementEntity)
    }


    @Transaction
    suspend fun insertProductWithStockAndMovement(
        stockEntity: StockEntity,
        movementEntity: InventoryMovementEntity
    ) {
        addStock(stockEntity)
        addInventoryMovement(movementEntity)
    }

    @Transaction
    @Query(
        """
    SELECT *
    FROM inventory_movement
    WHERE (:type IS NULL OR movement_type = :type)
    ORDER BY movement_date DESC
"""
    )
    fun getMovementsByType(type: String?): Flow<List<InventoryMovementWithDetails>>


    @Transaction
    @Query("""
    SELECT *
    FROM inventory_movement
    WHERE (:fromDate IS NULL OR movement_date >= :fromDate)
    AND (:toDate IS NULL OR movement_date <= :toDate)
    AND (:productId IS NULL OR id_product = :productId)
    AND (:movementType IS NULL OR movement_type = :movementType)
    ORDER BY movement_date DESC
""")
    fun getFilteredMovements(
        fromDate: LocalDateTime?,
        toDate: LocalDateTime?,
        productId: Long?,
        movementType: String?
    ): Flow<List<InventoryMovementWithDetails>>



    @Query("DELETE FROM stocks WHERE id_product = :idProduct AND id_stock != :idStock")
    suspend fun deleteStocksForProductExcept(idProduct: Long, idStock: Long)

}