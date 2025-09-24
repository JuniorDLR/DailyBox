package com.dailybox.management.data.database

import android.content.Context
import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver

fun getDatabase(context: Context): DailyBoxDatabase {
    val dbFile = context.getDatabasePath("dailyBox.db")
    return Room.databaseBuilder<DailyBoxDatabase>(
        context = context,
        name = dbFile.absolutePath
    ).setDriver(BundledSQLiteDriver())
        .build()
}

actual fun getDatabase(): DailyBoxDatabase {
    throw NotImplementedError("No-arg getDatabase is not supported on Android. Use getDatabase(context)")
}