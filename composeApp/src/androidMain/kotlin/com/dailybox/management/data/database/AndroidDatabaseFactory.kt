package com.dailybox.management.data.database

import androidx.room.RoomDatabase
import kotlinx.coroutines.Dispatchers


class AndroidDatabaseFactory(private val builder: RoomDatabase.Builder<DailyBoxDatabase>) {
    fun getDatabase(): DailyBoxDatabase {
        return builder
            .fallbackToDestructiveMigration(dropAllTables = true)
            .setQueryCoroutineContext(context = Dispatchers.IO)
            .build()
    }
}
