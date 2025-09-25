package com.dailybox.management.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dailybox.management.data.entities.AdminEntity

@Dao
interface AdminDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAdmin(adminEntity: AdminEntity)

    @Update
    suspend fun updateAdmin(adminEntity: AdminEntity)


    @Query("SELECT * FROM admin LIMIT 1")
    suspend fun getAdmin(): AdminEntity?

}