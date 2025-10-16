package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.dailybox.management.data.entities.InventoryMovementEntity


@Dao
interface InventoryMovementDao {


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addInventoryMovement(inventoryMovementEntity: InventoryMovementEntity)

//    @Transaction
//    @Query(
//        """
//    SELECT * FROM products
//    WHERE name LIKE '%' || :searchTerm || '%'
//    OR id_product IN (
//        SELECT id_product FROM inventory_movement WHERE description LIKE '%' || :searchTerm || '%'
//    )
//"""
//    )
//    suspend fun searchProductsOrMovements(searchTerm: String): List<String>

}