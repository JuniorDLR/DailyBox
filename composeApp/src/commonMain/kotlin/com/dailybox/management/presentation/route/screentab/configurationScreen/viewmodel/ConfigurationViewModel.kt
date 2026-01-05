package com.dailybox.management.presentation.route.screentab.configurationScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.backup.BackupService
import com.dailybox.management.data.database.DailyBoxDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ConfigurationViewModel(
    private val database: DailyBoxDatabase,
    private val backupService: BackupService
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()

    private val _backups = MutableStateFlow<List<String>>(emptyList())
    val backups = _backups.asStateFlow()

    private val _backupSuccess = MutableStateFlow<Boolean?>(null)
    val backupSuccess = _backupSuccess.asStateFlow()

    private val _restoreSuccess = MutableStateFlow<Boolean?>(null)
    val restoreSuccess = _restoreSuccess.asStateFlow()

    init {
        fetchBackups()
    }

    fun fetchBackups() {
        viewModelScope.launch {
            backupService.getBackups().onSuccess {
                _backups.value = it
            }
        }
    }

    fun backupDatabase() {
        viewModelScope.launch {
            _isLoading.value = true
            _backupSuccess.value = null
            try {
                // Using the specific database name constant
                val result = backupService.createBackup(DailyBoxDatabase.DB_NAME)
                if (result.isSuccess) {
                    _backupSuccess.value = true
                    fetchBackups() // Refresh list after backup
                } else {
                    _backupSuccess.value = false
                    result.exceptionOrNull()?.printStackTrace()
                }
            } catch (e: Exception) {
                _backupSuccess.value = false
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun restoreBackup(fileName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _restoreSuccess.value = null
            try {
                val result = backupService.restoreBackup(fileName, DailyBoxDatabase.DB_NAME)
                if (result.isSuccess) {
                    _restoreSuccess.value = true
                } else {
                    _restoreSuccess.value = false
                    result.exceptionOrNull()?.printStackTrace()
                }
            } catch (e: Exception) {
                _restoreSuccess.value = false
                e.printStackTrace()
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun restartApp() {
        backupService.restartApp()
    }
    
    fun resetState() {
        _backupSuccess.value = null
        _restoreSuccess.value = null
    }
}
