package com.dailybox.management.data.dao.product

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.dailybox.management.data.entities.InventoryMovementEntity
import com.dailybox.management.data.relations.ProductWithMovements


@Dao
interface InventoryMovementDao {


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addInventoryMovement(inventoryMovementEntity: InventoryMovementEntity)

    @Transaction
    @Query("""
    SELECT * 
    FROM products p 
    INNER JOIN inventory_movement i 
    ON p.id_product = i.id_product 
    WHERE p.name = :productName OR i.description = :description
""")
    suspend fun searchByProductNameOrMovementDescription(
        productName: String,
        description: String
    ): List<ProductWithMovements>

}