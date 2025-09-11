package com.dailybox.management.ui.route.mainScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.model.BottomNavItem
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.model.MainTab.DASHBOARD
import com.dailybox.management.ui.route.model.MainTab.DEBT
import com.dailybox.management.ui.route.model.MainTab.INVENTORY
import com.dailybox.management.ui.route.model.MainTab.PROFILE
import com.dailybox.management.ui.route.model.MainTab.REPORTS
import com.dailybox.management.ui.route.model.MainTab.SALES
import com.dailybox.management.ui.route.model.MainUIState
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
import com.dailybox.management.ui.route.shared.IconTabNavigation
import com.dailybox.management.ui.route.shared.InfoDefaulter
import com.dailybox.management.ui.route.shared.MainBottomNavigation
import com.dailybox.management.ui.route.shared.MainFabForTab
import com.dailybox.management.ui.route.shared.MainTopBar
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.bottomNavBackground
import com.dailybox.management.ui.theme.fabBackground
import com.dailybox.management.ui.theme.getAppDesignTokens
import com.dailybox.management.ui.theme.navItemActiveColor
import com.dailybox.management.ui.theme.navItemInactiveColor
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dashboard
import dailybox.composeapp.generated.resources.ic_debt
import dailybox.composeapp.generated.resources.ic_download
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_profile
import dailybox.composeapp.generated.resources.ic_reports
import dailybox.composeapp.generated.resources.ic_sales
import dailybox.composeapp.generated.resources.tab_dashboard
import dailybox.composeapp.generated.resources.tab_debt
import dailybox.composeapp.generated.resources.tab_inventory
import dailybox.composeapp.generated.resources.tab_profile
import dailybox.composeapp.generated.resources.tab_reports
import dailybox.composeapp.generated.resources.tab_sales
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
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
    val showNavigationRail = widthSizeClass != WindowWidthSizeClass.Compact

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
        DASHBOARD -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        INVENTORY -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        SALES -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        REPORTS -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        DEBT -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        PROFILE -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    }


    if (!showNavigationRail) {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            containerColor = appBackgroundColor,
            topBar = {
                if (!showNavigationRail) {
                    MainTopBar(
                        mainViewModel = mainViewModel,
                        selectedTab = mainUIState.selectedTab,
                        scrollBehavior = scrollBehavior,
                        navigationTo = { route ->
                            mainViewModel.navigateTo(route = route)
                        },
                        widthSizeClass = widthSizeClass
                    )
                }
            },
            bottomBar = {
                if (!showNavigationRail) {
                    MainBottomNavigation(
                        selectedTab = mainUIState.selectedTab,
                        onTabSelected = mainViewModel::onTabSelected,
                        designTokens = designTokens
                    )
                }
            },
            floatingActionButton = {
                if (!showNavigationRail) {
                    MainFabForTab(
                        productUIState = productUIState,
                        selectedTab = mainUIState.selectedTab,
                        onAdd = {
                            when (mainUIState.selectedTab) {
                                INVENTORY -> {
                                    if (productUIState.tab == TabField.PRODUCT) {
                                        mainViewModel.navigateTo(route = AppScreen.AddProduct.route)
                                    } else {
                                        mainViewModel.navigateTo(route = AppScreen.AddStockScreen.route)
                                    }
                                }

                                SALES -> {
                                    mainViewModel.navigateTo(route = AppScreen.AddSalesScreen.route)
                                }

                                DEBT -> {
                                    debtViewModel.showDialog(showDialog = true)
                                }

                                else -> {}
                            }
                        },
                        designTokens = designTokens
                    )
                }
            },
            floatingActionButtonPosition = FabPosition.End,
        ) { paddingValues ->

            MainContent(
                widthSizeClass = widthSizeClass,
                selectedTab = mainUIState.selectedTab,
                mainViewModel = mainViewModel,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)

            )
        }
    } else {

        var expanded by remember { mutableStateOf(value = false) }
        val showLine = when (mainUIState.selectedTab) {
            DASHBOARD, INVENTORY, SALES, DEBT, REPORTS -> true
            PROFILE -> false
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(color = appBackgroundColor)

        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .weight(weight = 1f)
            ) {
                MainContent(
                    selectedTab = mainUIState.selectedTab,
                    mainViewModel = mainViewModel,
                    widthSizeClass = widthSizeClass,
                    modifier = Modifier
                        .weight(weight = 1f)
                        .fillMaxHeight()
                )
                NavigationSideBar(
                    designTokens = designTokens,
                    mainUIState = mainUIState,
                    onTabSelected = { tab -> mainViewModel.onTabSelected(tab = tab) },
                    header = {
                        Column(
                            modifier = Modifier,
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(space = 5.dp)
                        ) {
                            when (mainUIState.selectedTab) {
                                DASHBOARD, INVENTORY -> {
                                    IconButton(onClick = { expanded = !expanded }) {
                                        Icon(
                                            imageVector = Icons.Filled.Menu,
                                            contentDescription = "Buscar",
                                            modifier = Modifier.size(size = designTokens.components.bottomBarIconSize)
                                        )
                                    }

                                }

                                REPORTS -> {
                                    IconButton(onClick = {}) {
                                        Image(
                                            painter = painterResource(resource = Res.drawable.ic_download),
                                            contentDescription = "Descargar",
                                            colorFilter = ColorFilter.tint(color = fabBackground)
                                        )
                                    }
                                }

                                DEBT -> {
                                    InfoDefaulter(
                                        title = "Activos: ",
                                        value = "4",
                                        designTokens = designTokens,
                                        isRail = true
                                    )

                                }

                                else -> {}

                            }

                            MainFabForTab(
                                isRail = true,
                                productUIState = productUIState,
                                selectedTab = mainUIState.selectedTab,
                                onAdd = {
                                    when (mainUIState.selectedTab) {
                                        INVENTORY -> {
                                            if (productUIState.tab == TabField.PRODUCT) {
                                                mainViewModel.navigateTo(route = AppScreen.AddProduct.route)
                                            } else {
                                                mainViewModel.navigateTo(route = AppScreen.AddStockScreen.route)
                                            }
                                        }

                                        SALES -> {
                                            mainViewModel.navigateTo(route = AppScreen.AddSalesScreen.route)
                                        }

                                        DEBT -> {
                                            debtViewModel.showDialog(showDialog = true)
                                        }


                                        else -> {}
                                    }
                                },
                                designTokens = designTokens
                            )
                            if (showLine) {
                                HorizontalDivider(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(height = 1.dp),
                                    thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                                )
                            }
                        }
                    }
                )
            }
        }
    }


    when (visibleDialog) {
        DashBoardOption.CustomLayout -> {}
        DashBoardOption.DownloadReports -> {}
        DashBoardOption.TopSellingProducts -> {
            DialogActionShared(onDismissRequest = { mainViewModel.dismissDialog() }, content = {
                TopSellingProductsDialogContent(
                    products = sampleTopSellingProducts, onClose = {
                        mainViewModel.dismissDialog()
                    }, designTokens = designTokens
                )
            })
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
fun NavigationSideBar(
    mainUIState: MainUIState,
    designTokens: DesignTokens,
    onTabSelected: (MainTab) -> Unit,
    header: @Composable (ColumnScope) -> Unit,
) {
    val scrollState = rememberScrollState()

    val requesters = remember {
        MainTab.entries.associateWith { BringIntoViewRequester() }
    }

    LaunchedEffect(mainUIState.selectedTab) {
        delay(timeMillis = 200)
        requesters[mainUIState.selectedTab]?.bringIntoView()
    }
    val navItems = listOf(
        BottomNavItem(
            tab = DASHBOARD,
            icon = painterResource(Res.drawable.ic_dashboard),
            label = stringResource(Res.string.tab_dashboard),
            contentDescription = stringResource(Res.string.tab_dashboard)
        ),
        BottomNavItem(
            tab = SALES,
            icon = painterResource(Res.drawable.ic_sales),
            label = stringResource(Res.string.tab_sales),
            contentDescription = stringResource(Res.string.tab_sales)
        ),
        BottomNavItem(
            tab = INVENTORY,
            icon = painterResource(Res.drawable.ic_inventory),
            label = stringResource(Res.string.tab_inventory),
            contentDescription = stringResource(Res.string.tab_inventory)
        ),
        BottomNavItem(
            tab = DEBT,
            icon = painterResource(Res.drawable.ic_debt),
            label = stringResource(Res.string.tab_debt),
            contentDescription = stringResource(Res.string.tab_debt)
        ),
        BottomNavItem(
            tab = REPORTS,
            icon = painterResource(Res.drawable.ic_reports),
            label = stringResource(Res.string.tab_reports),
            contentDescription = stringResource(Res.string.tab_reports)
        ),
        BottomNavItem(
            tab = PROFILE,
            icon = painterResource(Res.drawable.ic_profile),
            label = stringResource(Res.string.tab_profile),
            contentDescription = stringResource(Res.string.tab_profile)
        )
    )

    val navBarItemColors = NavigationRailItemColors(
        selectedIconColor = navItemActiveColor,
        selectedTextColor = navItemActiveColor,
        selectedIndicatorColor = Color.White,
        unselectedIconColor = navItemInactiveColor,
        unselectedTextColor = Color.Black,
        disabledIconColor = Color.Gray,
        disabledTextColor = Color.Gray,
    )
    NavigationRail(
        modifier = Modifier
            .width(width = 80.dp)
            .fillMaxHeight()
            .windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Vertical))
            .background(color = MaterialTheme.colorScheme.inverseSurface)
            .offset(x = (-1).dp),
        header = header,
        containerColor = bottomNavBackground
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .verticalScroll(state = scrollState),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            navItems.forEach { item ->
                val isSelected = mainUIState.selectedTab == item.tab
                NavigationRailItem(
                    modifier = Modifier.bringIntoViewRequester(
                        bringIntoViewRequester = requesters.getValue(
                            key = item.tab
                        )
                    ),
                    selected = isSelected,
                    onClick = {
                        onTabSelected(item.tab)
                    },
                    icon = {
                        IconTabNavigation(
                            painter = item.icon,
                            contentDescription = item.contentDescription ?: item.label,
                            tint = if (isSelected) navItemActiveColor else navItemInactiveColor,
                            size = designTokens.components.bottomBarIconSize
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            fontSize = designTokens.typography.textSmall,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    },
                    alwaysShowLabel = isSelected,
                    colors = navBarItemColors
                )
            }
        }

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
        DASHBOARD -> DashboardScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        INVENTORY -> InventoryScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        SALES -> SalesScreen(
            modifier = modifier, widthSizeClass = widthSizeClass, mainViewModel = mainViewModel
        )

        REPORTS -> ReportsScreen(modifier = modifier, widthSizeClass = widthSizeClass)
        DEBT -> DebtScreen(
            mainViewModel = mainViewModel, modifier = modifier, widthSizeClass = widthSizeClass
        )

        PROFILE -> ProfileScreen(modifier = modifier, widthSizeClass = widthSizeClass)
    }

}

