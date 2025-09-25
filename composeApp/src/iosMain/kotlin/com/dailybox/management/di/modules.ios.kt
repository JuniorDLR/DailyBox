package com.dailybox.management.di

import androidx.room.RoomDatabase
import com.dailybox.management.data.database.DailyBoxDatabase
import com.dailybox.management.data.database.iosDatabaseBuilder
import org.koin.dsl.module

actual val platformModule = module {
    single<RoomDatabase.Builder<DailyBoxDatabase>> {
        iosDatabaseBuilder()
    }
}


