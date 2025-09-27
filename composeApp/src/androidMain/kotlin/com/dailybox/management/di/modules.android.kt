package com.dailybox.management.di


import androidx.room.RoomDatabase
import com.dailybox.management.data.database.DailyBoxDatabase
import com.dailybox.management.data.database.androidDatabaseBuilder
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val platformModule = module {

    single<RoomDatabase.Builder<DailyBoxDatabase>> {
        androidDatabaseBuilder(context = androidContext())
    }
}
