package com.dailybox.management.data.database

import androidx.room.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSApplicationSupportDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun getDatabase(): DailyBoxDatabase {
    val baseDir = (NSSearchPathForDirectoriesInDomains(
        directory = NSApplicationSupportDirectory,
        domainMask = NSUserDomainMask,
        expandTilde = true
    ).firstOrNull() as? String) ?: ""

    // Ensure Application Support directory exists
    NSFileManager.defaultManager.createDirectoryAtPath(
        path = baseDir,
        withIntermediateDirectories = true,
        attributes = null,
        error = null
    )

    val dbPath = "$baseDir/dailyBox.db"
    return Room.databaseBuilder<DailyBoxDatabase>(
        name = dbPath
    ).setDriver(BundledSQLiteDriver())
        .build()
}