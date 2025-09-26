package com.dailybox.management.data.database

import androidx.room.RoomDatabaseConstructor


actual object AppDatabaseConstructor : RoomDatabaseConstructor<DailyBoxDatabase> {
    override fun initialize(): DailyBoxDatabase {
        // This will be called with the proper context from the DI module
        throw NotImplementedError("Use the DI module to provide the database instance")
    }
}
