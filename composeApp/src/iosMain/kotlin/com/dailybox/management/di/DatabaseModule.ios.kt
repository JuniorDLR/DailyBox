package com.dailybox.management.di

import com.dailybox.management.data.database.DailyBoxDatabase
import com.dailybox.management.data.database.IOSDatabaseFactory
import androidx.room.RoomDatabase.Builder

actual fun createDatabase(builder: Builder<DailyBoxDatabase>): DailyBoxDatabase {
    return IOSDatabaseFactory(builder).getDatabase()
}
