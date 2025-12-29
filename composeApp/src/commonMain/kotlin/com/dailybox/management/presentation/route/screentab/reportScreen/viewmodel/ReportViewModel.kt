package com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel

import androidx.lifecycle.ViewModel
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportUIState
import com.dailybox.management.presentation.route.screentab.reportScreen.model.SelectedChipReport
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ReportViewModel : ViewModel() {

    private val _reportUIState = MutableStateFlow(value = ReportUIState())
    val reportUIState: StateFlow<ReportUIState> = _reportUIState.asStateFlow()

    fun selectChipReport(chip: SelectedChipReport) {
        _reportUIState.update { salesUIState ->
            salesUIState.copy(selectedChipReport = chip)
        }
    }

    fun openFullReportUI(type: ReportType) {
        _reportUIState.update { it.copy(showFullReport = type) }
    }

    fun dismissFullReportUI() {
        _reportUIState.update { it.copy(showFullReport = null) }
    }
}