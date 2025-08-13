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
import com.dailybox.management.ui.route.screentab.productScreen.ProductsScreen
import com.dailybox.management.ui.route.screentab.ProfileScreen
import com.dailybox.management.ui.route.screentab.ReportsScreen
import com.dailybox.management.ui.route.screentab.SalesScreen
import com.dailybox.management.ui.route.screentab.productScreen.model.ShowDialog
import com.dailybox.management.ui.route.screentab.productScreen.model.TabField
import com.dailybox.management.ui.route.screentab.productScreen.viewmodel.ProductViewModel
import com.dailybox.management.ui.route.shared.MainBottomNavigation
import com.dailybox.management.ui.route.shared.MainFabForTab
import com.dailybox.management.ui.route.shared.MainTopBar
import com.dailybox.management.ui.route.viewmodel.MainViewModel
import com.dailybox.management.ui.theme.appBackgroundColor
import org.koin.compose.viewmodel.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MainViewModel = koinViewModel(),
    productViewModel: ProductViewModel = koinViewModel(),
    widthSizeClass: WindowWidthSizeClass
) {

    val mainUIState by mainViewModel.mainViewModel.collectAsState()
    val productUIState by productViewModel.productUIState.collectAsState()


    val scrollBehavior = when (mainUIState.selectedTab) {
        MainTab.DASHBOARD -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.PRODUCTS -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        MainTab.SALES -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.REPORTS -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.DEBT -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.PROFILE -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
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
                onTabSelected = mainViewModel::onTabSelected
            )
        },
        floatingActionButton = {
            MainFabForTab(
                productUIState=productUIState,
                selectedTab = mainUIState.selectedTab,
                onAdd = {
                    when (mainUIState.selectedTab) {
                        MainTab.PRODUCTS -> {
                            if (productUIState.uiDialogState.tab == TabField.PRODUCT) {
                                productViewModel.showAddDialogPI(showDialog = ShowDialog.ProductDialog)
                            } else {
                                productViewModel.showAddDialogPI(showDialog = ShowDialog.StockDialog)
                            }
                        }

                        MainTab.SALES -> {}
                        MainTab.DEBT -> {}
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
        MainTab.PRODUCTS -> ProductsScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        MainTab.SALES -> SalesScreen(modifier)
        MainTab.REPORTS -> ReportsScreen(modifier)
        MainTab.DEBT -> DebtScreen(modifier)
        MainTab.PROFILE -> ProfileScreen(modifier)
    }

}

