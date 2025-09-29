package com.dailybox.management.data.database

import androidx.room.RoomDatabase

expect class DatabaseFactory {
    fun create(): RoomDatabase.Builder<DailyBoxDatabase>
}
