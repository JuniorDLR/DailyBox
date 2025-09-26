package com.dailybox.management.data.database

import androidx.room.RoomDatabaseConstructor


actual object AppDatabaseConstructor : RoomDatabaseConstructor<DailyBoxDatabase> {
    override fun initialize(): DailyBoxDatabase {
        return iosDatabaseBuilder().build()
    }
}
