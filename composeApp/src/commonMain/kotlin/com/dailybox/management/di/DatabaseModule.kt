package com.dailybox.management.di

import androidx.room.RoomDatabase.Builder
import com.dailybox.management.data.database.DailyBoxDatabase
import org.koin.dsl.module

expect fun createDatabase(builder: Builder<DailyBoxDatabase>): DailyBoxDatabase

val databaseModule = module {
    single<DailyBoxDatabase> { createDatabase(get()) }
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
