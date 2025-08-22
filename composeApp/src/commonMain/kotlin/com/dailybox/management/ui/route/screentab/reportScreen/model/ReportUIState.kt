package com.dailybox.management.ui.route.screentab.reportScreen.model

data class ReportUIState(
    val selectedChipReport: SelectedChipReport = SelectedChipReport.TODAY
)

enum class SelectedChipReport {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    ALL
}
