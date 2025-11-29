package com.dailybox.management.presentation.route.screentab.dashboardScreen.model

data class DashboardUiState(
    val isLoading: Boolean = true,
    val error: String? = null,
    val dailySalesTotal: Double = 0.0,
    val dailySalesCount: Int = 0,
    val weeklySalesTotal: Double = 0.0,
    val productsSoldThisMonth: Int = 0,
    val pendingDebtsCount: Int = 0,
    val topDebtors: List<DebtorInfo> = emptyList(),
    val topSellingProducts: List<ProductSales> = emptyList()
)
