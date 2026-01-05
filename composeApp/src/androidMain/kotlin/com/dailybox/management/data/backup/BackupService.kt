package com.dailybox.management.data.backup

import android.content.Context
import android.os.Environment
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AndroidBackupService(private val context: Context) : BackupService {
    override suspend fun createBackup(databaseName: String): Result<String> = withContext(Dispatchers.IO) {
        try {
            val dbFile = context.getDatabasePath(databaseName)
            if (!dbFile.exists()) {
                return@withContext Result.failure(Exception("Database file not found: ${dbFile.absolutePath}"))
            }

            // Create backup directory in Downloads
            val backupDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!backupDir.exists()) {
                backupDir.mkdirs()
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val backupFileName = "DailyBox_Backup_$timestamp.db"
            val backupFile = File(backupDir, backupFileName)

            dbFile.copyTo(backupFile, overwrite = true)
            
            val walFile = File(dbFile.path + "-wal")
            val shmFile = File(dbFile.path + "-shm")
            
            if (walFile.exists()) {
                walFile.copyTo(File(backupDir, "$backupFileName-wal"), overwrite = true)
            }
            if (shmFile.exists()) {
                shmFile.copyTo(File(backupDir, "$backupFileName-shm"), overwrite = true)
            }

            Result.success(backupFile.absolutePath)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    override suspend fun getBackups(): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val backupDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!backupDir.exists() || !backupDir.isDirectory) {
                return@withContext Result.success(emptyList())
            }

            val files = backupDir.listFiles { file ->
                file.name.startsWith("DailyBox_Backup_") && file.name.endsWith(".db")
            }?.map { it.name }?.sortedDescending() ?: emptyList()

            Result.success(files)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun restoreBackup(fileName: String, databaseName: String): Result<Boolean> = withContext(Dispatchers.IO) {
        try {
            val backupDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            val sourceFile = File(backupDir, fileName)
            
            if (!sourceFile.exists()) {
                 return@withContext Result.failure(Exception("Backup file not found"))
            }

            val dbFile = context.getDatabasePath(databaseName)
            
            // Delete WAL/SHM first to ensure consistency after overwrite
            File(dbFile.path + "-wal").delete()
            File(dbFile.path + "-shm").delete()
            
            // Overwrite DB
            sourceFile.copyTo(dbFile, overwrite = true)
            
            // Restore WAL/SHM if they exist in backup
            val sourceWal = File(backupDir, "$fileName-wal")
            val sourceShm = File(backupDir, "$fileName-shm")
            
            if (sourceWal.exists()) {
                sourceWal.copyTo(File(dbFile.path + "-wal"), overwrite = true)
            }
            if (sourceShm.exists()) {
                sourceShm.copyTo(File(dbFile.path + "-shm"), overwrite = true)
            }
            
            Result.success(true)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun restartApp() {
        val packageManager = context.packageManager
        val intent = packageManager.getLaunchIntentForPackage(context.packageName)
        val componentName = intent?.component
        val mainIntent = android.content.Intent.makeRestartActivityTask(componentName)
        context.startActivity(mainIntent)
        Runtime.getRuntime().exit(0)
    }
}
