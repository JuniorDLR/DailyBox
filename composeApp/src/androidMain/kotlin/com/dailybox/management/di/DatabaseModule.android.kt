package com.dailybox.management.di

import com.dailybox.management.data.database.AndroidDatabaseFactory
import com.dailybox.management.data.database.DailyBoxDatabase
import androidx.room.RoomDatabase.Builder

actual fun createDatabase(builder: Builder<DailyBoxDatabase>): DailyBoxDatabase {
    return AndroidDatabaseFactory(builder).getDatabase()
}
