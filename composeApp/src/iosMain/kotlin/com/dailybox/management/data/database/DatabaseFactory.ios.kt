package com.dailybox.management.data.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import platform.Foundation.NSHomeDirectory

actual fun getDatabase(): DailyBoxDatabase {
    val dbPath = NSHomeDirectory() + "/dailyBox.db"
    return Room.databaseBuilder<DailyBoxDatabase>(
        name = dbPath
    ).setDriver(BundledSQLiteDriver())
        .build()
}