package com.dailybox.management.presentation.route.screentab.reportScreen.model

import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.sale.ProductReportSummary

data class ReportUIState(
    val selectedChipReport: SelectedChipReport = SelectedChipReport.TODAY,
    val showFullReport: ReportType? = null,
    val productReports: List<ProductReportSummary> = emptyList(),
    val expenseReports: List<ExpenseEntity> = emptyList(),
    val productPagingItems: PaginatedItems<ProductReportSummary> = PaginatedItems(),
    val expensePagingItems: PaginatedItems<ExpenseEntity> = PaginatedItems(),
    val totalSales: Double = 0.0,
    val totalProfit: Double = 0.0,
    val isLoading: Boolean = false
)

data class PaginatedItems<T>(
    val items: List<T> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false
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
