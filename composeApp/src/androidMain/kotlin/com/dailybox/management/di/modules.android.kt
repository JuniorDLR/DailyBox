package com.dailybox.management.di


import com.dailybox.management.data.database.DatabaseFactory
import org.koin.android.ext.koin.androidApplication
import org.koin.dsl.module

actual val platformModule = module {

    single { DatabaseFactory(context = androidApplication()) }
}
