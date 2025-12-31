package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import com.dailybox.management.data.entities.InventoryMovementEntity


@Dao
interface InventoryMovementDao {


    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addInventoryMovement(inventoryMovementEntity: InventoryMovementEntity)

}