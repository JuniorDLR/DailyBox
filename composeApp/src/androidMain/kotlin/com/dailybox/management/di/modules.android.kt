package com.dailybox.management.di


import com.dailybox.management.data.backup.AndroidBackupService
import com.dailybox.management.data.backup.BackupService
import com.dailybox.management.data.database.DatabaseFactory
import com.dailybox.management.data.database.createDataStore
import com.dailybox.management.util.ToastManager
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.bind
import org.koin.dsl.module

actual val platformModule = module {

    singleOf(::DatabaseFactory)
    singleOf(::AndroidBackupService) bind BackupService::class
    single { ToastManager(context = androidContext()) }
    single { createDataStore(context = androidContext()) }
}
