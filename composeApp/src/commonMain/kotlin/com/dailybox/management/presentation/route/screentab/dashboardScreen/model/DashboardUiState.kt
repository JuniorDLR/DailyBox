package com.dailybox.management.presentation.route.screentab.dashboardScreen.model

import com.dailybox.management.domain.debt.model.DebtorSummary

data class DashboardUiState(
    val dailySalesTotal: Double = 0.0,
    val dailySalesCount: Int = 0,
    val debtorsCount: Int = 0,
    val topDebtors: List<DebtorSummary> = emptyList(),
    val weeklySalesTotal: Double = 0.0,
    val monthlyProductsSold: Int = 0
)
