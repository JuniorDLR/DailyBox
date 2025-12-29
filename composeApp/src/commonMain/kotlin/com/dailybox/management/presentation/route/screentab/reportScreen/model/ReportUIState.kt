package com.dailybox.management.presentation.route.screentab.reportScreen.model

data class ReportUIState(
    val selectedChipReport: SelectedChipReport = SelectedChipReport.TODAY,
    val showFullReport: ReportType? = null
)

enum class SelectedChipReport {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    ALL
}

enum class ReportType {
    PRODUCTS,
    EXPENSES
}
