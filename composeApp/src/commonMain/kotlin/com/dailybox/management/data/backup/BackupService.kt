package com.dailybox.management.data.backup

interface BackupService {
    suspend fun createBackup(databaseName: String): Result<String>
    suspend fun getBackups(): Result<List<String>>
    suspend fun restoreBackup(fileName: String, databaseName: String): Result<Boolean>
    fun restartApp()
}
