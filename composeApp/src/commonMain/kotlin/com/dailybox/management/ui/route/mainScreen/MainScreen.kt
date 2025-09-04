package com.dailybox.management.ui.route.mainScreen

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
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.screentab.dashboardScreen.DashboardScreen
import com.dailybox.management.ui.route.screentab.dashboardScreen.SoldProduct
import com.dailybox.management.ui.route.screentab.dashboardScreen.TopSellingProductsDialogContent
import com.dailybox.management.ui.route.screentab.debtScreen.DebtScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.InventoryScreen
import com.dailybox.management.ui.route.screentab.profileScreen.ProfileScreen
import com.dailybox.management.ui.route.screentab.reportScreen.ReportsScreen
import com.dailybox.management.ui.route.screentab.salesScreen.SalesScreen
import com.dailybox.management.ui.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.route.shared.DialogActionShared
import com.dailybox.management.ui.route.shared.MainBottomNavigation
import com.dailybox.management.ui.route.shared.MainFabForTab
import com.dailybox.management.ui.route.shared.MainTopBar
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.getAppDesignTokens
import org.koin.compose.viewmodel.koinViewModel


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    mainViewModel: MainViewModel,
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    debtViewModel: DebtViewModel = koinViewModel(),
    widthSizeClass: WindowWidthSizeClass,
) {
    val designTokens = getAppDesignTokens(widthSizeClass)

    val mainUIState by mainViewModel.mainViewModel.collectAsState()
    val visibleDialog by mainViewModel.visibleDialog.collectAsState()
    val productUIState by inventoryViewModel.productUIState.collectAsState()


    val sampleTopSellingProducts = listOf(
        SoldProduct("Café Espresso", 1250),
        SoldProduct("Croissant de Almendra", 980),
        SoldProduct("Jugo de Naranja Natural", 850),
        SoldProduct("Sándwich de Pollo", 720),
        SoldProduct("Muffin de Chocolate", 605),
        SoldProduct("Té Verde", 500),
        SoldProduct("Pastel de Zanahoria", 450),
        SoldProduct("Ensalada César", 400),
        SoldProduct("Burrito de Frijoles", 380),
        SoldProduct("Tarta de Manzana", 320),
    )

    val scrollBehavior = when (mainUIState.selectedTab) {
        MainTab.DASHBOARD -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.INVENTORY -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        MainTab.SALES -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.REPORTS -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        MainTab.DEBT -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        MainTab.PROFILE -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    }


    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = appBackgroundColor,
        topBar = {
            MainTopBar(
                mainViewModel = mainViewModel,
                selectedTab = mainUIState.selectedTab,
                scrollBehavior = scrollBehavior,
                navigationTo = { route ->
                    mainViewModel.navigateTo(route = route)
                },
                widthSizeClass = widthSizeClass
            )
        },
        bottomBar = {
            MainBottomNavigation(
                selectedTab = mainUIState.selectedTab,
                onTabSelected = mainViewModel::onTabSelected,
                designTokens = designTokens
            )
        },
        floatingActionButton = {
            MainFabForTab(
                productUIState = productUIState,
                selectedTab = mainUIState.selectedTab,
                onAdd = {
                    when (mainUIState.selectedTab) {
                        MainTab.INVENTORY -> {
                            if (productUIState.tab == TabField.PRODUCT) {
                                mainViewModel.navigateTo(route = AppScreen.AddProduct.route)
                            } else {
                                mainViewModel.navigateTo(route = AppScreen.AddStockScreen.route)
                            }
                        }

                        MainTab.SALES -> {
                            mainViewModel.navigateTo(route = AppScreen.AddSalesScreen.route)
                        }

                        MainTab.DEBT -> {
                            debtViewModel.showDialog(showDialog = true)
                        }

                        else -> {}
                    }
                },
                designTokens = designTokens
            )
        },
        floatingActionButtonPosition = FabPosition.End,
    ) { paddingValues ->
        MainContent(
            widthSizeClass = widthSizeClass,
            selectedTab = mainUIState.selectedTab,
            mainViewModel = mainViewModel,
            modifier = Modifier.padding(paddingValues)
        )
    }

    when (visibleDialog) {
        DashBoardOption.CustomLayout -> {}
        DashBoardOption.DownloadReports -> {}
        DashBoardOption.TopSellingProducts -> {
            DialogActionShared(
                onDismissRequest = { mainViewModel.dismissDialog() },
                content = {
                    TopSellingProductsDialogContent(
                        products = sampleTopSellingProducts,
                        onClose = {
                            mainViewModel.dismissDialog()
                        },
                        designTokens = designTokens
                    )
                }
            )
        }


        InventoryOption.AmountHighToLow -> {}
        InventoryOption.AmountLowToHigh -> {}
        InventoryOption.InventoryMovement -> {}
        InventoryOption.NameAZ -> {}
        InventoryOption.NameZA -> {}
        InventoryOption.PriceHighToLow -> {}
        InventoryOption.PriceLowToHigh -> {}
        null -> {}
    }

}


@Composable
fun MainContent(
    selectedTab: MainTab,
    modifier: Modifier,
    widthSizeClass: WindowWidthSizeClass,
    mainViewModel: MainViewModel
) {
    when (selectedTab) {
        MainTab.DASHBOARD -> DashboardScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        MainTab.INVENTORY -> InventoryScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        MainTab.SALES -> SalesScreen(
            modifier = modifier,
            widthSizeClass = widthSizeClass,
            mainViewModel = mainViewModel
        )

        MainTab.REPORTS -> ReportsScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        MainTab.DEBT -> DebtScreen(
            mainViewModel = mainViewModel,
            modifier = modifier,
            widthSizeClass = widthSizeClass
        )

        MainTab.PROFILE -> ProfileScreen(modifier = modifier, widthSizeClass = widthSizeClass)
    }

}

