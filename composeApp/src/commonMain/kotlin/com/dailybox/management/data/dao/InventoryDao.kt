package com.dailybox.management.data.dao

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
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import kotlinx.coroutines.flow.Flow

@Dao
interface InventoryDao {


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addStock(stockEntity: StockEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addMovement(movementEntity: InventoryMovementEntity)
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


    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateStock(stockEntity: StockEntity)

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addInventoryMovement(inventoryMovementEntity: InventoryMovementEntity)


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
        addMovement(movementEntity)
    }
    @Query("""
    SELECT 
        p.name AS productName,
        p.measure AS productMeasure,
        im.movement_type AS movementType,
        im.amount AS amount,
        im.movement_date AS movementDate,
        im.total AS total,
        im.description AS description,
        s.id_sale AS saleId,
        s.total_sale AS saleTotal
    FROM inventory_movement AS im
    INNER JOIN products AS p ON im.id_product = p.id_product
    LEFT JOIN sales AS s ON im.id_sale = s.id_sale
    WHERE (:type IS NULL OR im.movement_type = :type)
    ORDER BY im.movement_date DESC
""")
    fun getMovementsByType(type: String?): Flow<List<InventoryMovementUI>>



}