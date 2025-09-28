package com.dailybox.management.di


import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.dailybox.management.data.database.DailyBoxDatabase
import com.dailybox.management.data.database.DatabaseFactory
import org.koin.dsl.module


val databaseModule = module {
    single {
        get<DatabaseFactory>().create()
            .setDriver(BundledSQLiteDriver())
            .build()
    }
    single { get<DailyBoxDatabase>().admin() }
    single { get<DailyBoxDatabase>().baseOfDebt() }
    single { get<DailyBoxDatabase>().debtorDao() }
    single { get<DailyBoxDatabase>().expenseDao() }
    single { get<DailyBoxDatabase>().inventoryMovementDao() }
    single { get<DailyBoxDatabase>().productDao() }
    single { get<DailyBoxDatabase>().saleDao() }
    single { get<DailyBoxDatabase>().salesDetailDao() }
    single { get<DailyBoxDatabase>().stockDao() }
    single { get<DailyBoxDatabase>().unitDao() }

}
