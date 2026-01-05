package com.dailybox.management.presentation.route.model

data class MainUIState(
    val selectedTab: MainTab = MainTab.DASHBOARD,
    val isLoading: Boolean = false,
    val totalActiveDebts: Int = 0,
    val totalPendingAmount: Double = 0.0,
    val topClients: List<String> = emptyList()
)


enum class MainTab {
    DASHBOARD,
    INVENTORY,
    SALES,
    REPORTS,
    DEBT,
    PROFILE,
    CONFIGURATION

}
