package com.dailybox.management.di

import com.dailybox.management.data.database.DatabaseFactory
import com.dailybox.management.data.database.createDataStore
import com.dailybox.management.util.ToastManager
import org.koin.dsl.module

actual val platformModule = module {
    single { DatabaseFactory() }
    single { ToastManager() }
    single { createDataStore() }
}


