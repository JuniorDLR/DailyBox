package com.dailybox.management.ui.route

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.screentab.DashboardScreen
import com.dailybox.management.ui.route.screentab.DebtScreen
import com.dailybox.management.ui.route.screentab.ProductsScreen
import com.dailybox.management.ui.route.screentab.ProfileScreen
import com.dailybox.management.ui.route.screentab.ReportsScreen
import com.dailybox.management.ui.route.screentab.SalesScreen
import com.dailybox.management.ui.route.shared.MainBottomNavigation
import com.dailybox.management.ui.route.shared.MainFabForTab
import com.dailybox.management.ui.route.shared.MainTopBar
import com.dailybox.management.ui.route.viewmodel.MainViewModel
import com.dailybox.management.ui.theme.appBackgroundColor


@Composable
fun MainScreen(
    viewModel: MainViewModel = hiltViewModel(),
    onNavigation: (String) -> Unit
) {
    val mainUIState by viewModel.mainViewModel.collectAsState()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = appBackgroundColor,
        topBar = {
            MainTopBar(selectedTab = mainUIState.selectedTab)
        },
        bottomBar = {
            MainBottomNavigation(
                selectedTab = mainUIState.selectedTab,
                onTabSelected =viewModel::onTabSelected
            )
        },
        floatingActionButton = {
            MainFabForTab(
                selectedTab = mainUIState.selectedTab,
                onAdd = {
                    when (mainUIState.selectedTab) {
                        MainTab.PRODUCTS -> onNavigation("")
                        MainTab.SALES -> onNavigation("")
                        MainTab.DEBT -> onNavigation("")
                        else -> {}
                    }
                }
            )
        },
        floatingActionButtonPosition = FabPosition.End,
    ) { paddingValues ->
        MainContent(
            selectedTab = mainUIState.selectedTab,
            modifier = Modifier.padding(paddingValues)
        )
    }
}


@Composable
fun MainContent(selectedTab: MainTab, modifier: Modifier) {
    when (selectedTab) {
        MainTab.DASHBOARD -> DashboardScreen(modifier)
        MainTab.PRODUCTS -> ProductsScreen(modifier)
        MainTab.SALES -> SalesScreen(modifier)
        MainTab.REPORTS -> ReportsScreen(modifier)
        MainTab.DEBT -> DebtScreen(modifier)
        MainTab.PROFILE -> ProfileScreen(modifier)
    }

}

