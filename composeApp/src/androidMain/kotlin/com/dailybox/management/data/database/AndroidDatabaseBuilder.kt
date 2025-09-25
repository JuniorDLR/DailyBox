package com.dailybox.management.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase

fun androidDatabaseBuilder(context: Context): RoomDatabase.Builder<DailyBoxDatabase> {
    val dbFile = context.applicationContext.getDatabasePath("dailybox.db")
    return Room.databaseBuilder(
        context = context,
        name = dbFile.absolutePath
    )
}