package com.dailybox.management.data.database

import androidx.room.ConstructedBy
import androidx.room.RoomDatabaseConstructor

@ConstructedBy(AppDatabaseConstructor::class)
actual object AppDatabaseConstructor : RoomDatabaseConstructor<DailyBoxDatabase> {
    actual override fun initialize(): DailyBoxDatabase {
        // This will be called with the proper context from the DI module
        throw NotImplementedError("Use the DI module to provide the database instance")
    }
}
