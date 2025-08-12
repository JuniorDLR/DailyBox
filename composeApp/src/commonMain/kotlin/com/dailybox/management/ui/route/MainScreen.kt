package com.dailybox.management.ui.route

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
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
import org.koin.compose.viewmodel.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel = koinViewModel(),
    widthSizeClass: WindowWidthSizeClass,
    onNavigation: (String) -> Unit
) {
    val topAppBarState = rememberTopAppBarState()
    val mainUIState by viewModel.mainViewModel.collectAsState()


    // 1. pinnedScrollBehavior: La barra superior permanece fija y siempre visible.
    val pinned = TopAppBarDefaults.pinnedScrollBehavior(topAppBarState)

    // 2. exitUntilCollapsedScrollBehavior: La barra se colapsa a una altura menor al desplazarse hacia abajo y se expande al desplazarse hacia arriba.
    // Aunque este se puede usar con SmallTopAppBar, su efecto es más notorio con Medium/LargeTopAppBar.
    val collapse = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(topAppBarState)

    // 3. enterAlwaysScrollBehavior: La barra desaparece al desplazarse hacia abajo y reaparece inmediatamente al desplazarse hacia arriba.
    val always = TopAppBarDefaults.enterAlwaysScrollBehavior(topAppBarState)


    val scrollBehavior = when (mainUIState.selectedTab) {
        MainTab.DASHBOARD -> pinned
        MainTab.PRODUCTS -> always
        MainTab.SALES -> pinned
        MainTab.REPORTS -> pinned
        MainTab.DEBT -> pinned
        MainTab.PROFILE -> pinned
    }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = appBackgroundColor,
        topBar = {
            MainTopBar(selectedTab = mainUIState.selectedTab, scrollBehavior = scrollBehavior)
        },
        bottomBar = {
            MainBottomNavigation(
                selectedTab = mainUIState.selectedTab,
                onTabSelected = viewModel::onTabSelected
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
            widthSizeClass = widthSizeClass,
            selectedTab = mainUIState.selectedTab,
            modifier = Modifier.padding(paddingValues)
        )
    }
}


@Composable
fun MainContent(
    selectedTab: MainTab,
    modifier: Modifier,
    widthSizeClass: WindowWidthSizeClass
) {
    when (selectedTab) {
        MainTab.DASHBOARD -> DashboardScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        MainTab.PRODUCTS -> ProductsScreen(modifier)
        MainTab.SALES -> SalesScreen(modifier)
        MainTab.REPORTS -> ReportsScreen(modifier)
        MainTab.DEBT -> DebtScreen(modifier)
        MainTab.PROFILE -> ProfileScreen(modifier)
    }

}

