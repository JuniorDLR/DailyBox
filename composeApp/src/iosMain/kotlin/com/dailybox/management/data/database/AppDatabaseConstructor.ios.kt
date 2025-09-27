package com.dailybox.management.data.database

import androidx.room.ConstructedBy
import androidx.room.RoomDatabaseConstructor

@ConstructedBy(AppDatabaseConstructor::class)
actual object AppDatabaseConstructor : RoomDatabaseConstructor<DailyBoxDatabase> {
    actual override fun initialize(): DailyBoxDatabase {
        return iosDatabaseBuilder().build()
    }
}
