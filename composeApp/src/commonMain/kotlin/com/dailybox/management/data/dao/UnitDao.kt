package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.UnitEntity

@Dao
interface UnitDao {

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun addUnit(unitEntity: UnitEntity): Long


    @Update(onConflict = OnConflictStrategy.ABORT)
    suspend fun updateUnit(unitEntity: UnitEntity)

    @Delete
    suspend fun deleteUnit(unitEntity: UnitEntity)

    @Query(value = "DELETE FROM units WHERE id_unit=:idUnit")
    suspend fun deleteUnitById(idUnit: Long)


}