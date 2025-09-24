package com.dailybox.management.di


import com.dailybox.management.data.database.DailyBoxDatabase
import com.dailybox.management.data.database.getDatabase
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

actual val platformModule = module {

    single<DailyBoxDatabase> {
        getDatabase(context = androidContext())
    }
}
