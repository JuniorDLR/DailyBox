package com.dailybox.management.presentation.route.mainScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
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
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowSizeClass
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailybox.management.domain.user.usecase.SessionState
import com.dailybox.management.presentation.route.model.AppScreen
import com.dailybox.management.presentation.route.model.BottomNavItem
import com.dailybox.management.presentation.route.model.MainTab
import com.dailybox.management.presentation.route.model.MainTab.DASHBOARD
import com.dailybox.management.presentation.route.model.MainTab.DEBT
import com.dailybox.management.presentation.route.model.MainTab.INVENTORY
import com.dailybox.management.presentation.route.model.MainTab.PROFILE
import com.dailybox.management.presentation.route.model.MainTab.REPORTS
import com.dailybox.management.presentation.route.model.MainTab.SALES
import com.dailybox.management.presentation.route.model.MainUIState
import com.dailybox.management.presentation.route.screentab.dashboardScreen.DashboardScreen
import com.dailybox.management.presentation.route.screentab.dashboardScreen.TopSellingProductsDialogContent
import com.dailybox.management.presentation.route.screentab.debtScreen.DebtScreen
import com.dailybox.management.presentation.route.screentab.debtScreen.model.HandledButtonDebt
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.InventoryScreen
import com.dailybox.management.presentation.route.screentab.profileScreen.ProfileScreen
import com.dailybox.management.presentation.route.screentab.reportScreen.ReportsScreen
import com.dailybox.management.presentation.route.screentab.salesScreen.SalesScreen
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel.DashboardViewModel
import com.dailybox.management.presentation.route.screentab.profileScreen.ProfileViewModel
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.BackHandler
import com.dailybox.management.presentation.route.shared.ConfirmationDialog
import com.dailybox.management.presentation.route.shared.DialogActionShared
import com.dailybox.management.presentation.route.shared.GetOptionByScreen
import com.dailybox.management.presentation.route.shared.IconTabNavigation
import com.dailybox.management.presentation.route.shared.MainBottomNavigation
import com.dailybox.management.presentation.route.shared.MainFabForTab
import com.dailybox.management.presentation.route.shared.MainTopBar
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.bottomNavBackground
import com.dailybox.management.presentation.theme.fabBackground
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.navItemActiveColor
import com.dailybox.management.presentation.theme.navItemInactiveColor
import com.dailybox.management.util.DeviceConfiguration
import com.dailybox.management.presentation.theme.AppDesign
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dashboard
import dailybox.composeapp.generated.resources.ic_debt
import dailybox.composeapp.generated.resources.ic_download
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_profile
import dailybox.composeapp.generated.resources.ic_receipt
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
import com.dailybox.management.presentation.route.screentab.configurationScreen.ConfigurationScreen
import com.dailybox.management.presentation.route.screentab.configurationScreen.viewmodel.ConfigurationViewModel
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import com.dailybox.management.presentation.route.model.MainTab.CONFIGURATION


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    debtViewModel: DebtViewModel,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass,
    mainViewModel: MainViewModel,
    dashboardViewModel: DashboardViewModel,
    salesViewModel: SalesViewModel,
    reportViewModel: ReportViewModel,
    profileViewModel: ProfileViewModel,
    configurationViewModel: ConfigurationViewModel
) {
    val topSellingProducts by mainViewModel.topSellingProducts.collectAsState()
    val mainUIState by mainViewModel.mainViewModel.collectAsState()
    val visibleDialog by mainViewModel.visibleDialog.collectAsState()
    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()
    val showNavigationRail = windowSizeClass.widthSizeClass != WindowWidthSizeClass.Compact

    val deviceConfiguration =
        DeviceConfiguration.fromWindowSizeClass(windowSizeClass = windowSizeClass)
    val designTokens = if (deviceConfiguration == DeviceConfiguration.MOBILE_LANDSCAPE) {
        AppDesign.Compact
    } else {
        getAppDesignTokens(windowSizeClass = windowSizeClass)
    }

    val sessionState by mainViewModel.sessionState.collectAsStateWithLifecycle()
    var showExitDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = true) {
        showExitDialog = true
    }

    if (showExitDialog) {
        ConfirmationDialog(
            title = "Cerrar Sesión",
            text = "¿Estás seguro que deseas cerrar sesión?",
            onDismiss = { showExitDialog = false },
            onConfirm = {
                showExitDialog = false
                mainViewModel.onLogOut()
            }
        )
    }

    LaunchedEffect(sessionState) {
        when (sessionState) {
            is SessionState.LoggedIn -> {}
            is SessionState.LoggedOut -> {
                mainViewModel.navigateTo(route = AppScreen.Login.route)
            }
            is SessionState.LoggedLoading -> {}
        }
    }

    val scrollBehavior = when (mainUIState.selectedTab) {
        DASHBOARD -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        INVENTORY -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        SALES -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        REPORTS -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        DEBT -> TopAppBarDefaults.enterAlwaysScrollBehavior(rememberTopAppBarState())
        PROFILE -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
        CONFIGURATION -> TopAppBarDefaults.pinnedScrollBehavior(rememberTopAppBarState())
    }

    if (!showNavigationRail) {
        CompactLayout(
            mainViewModel = mainViewModel,
            mainUIState = mainUIState,
            inventoryUIState = inventoryUIState,
            windowSizeClass = windowSizeClass,
            scrollBehavior = scrollBehavior,
            debtViewModel = debtViewModel,
            onTabSelected = mainViewModel::onTabSelected,
            inventoryViewModel = inventoryViewModel,
            navigateTo = mainViewModel::navigateTo,
            dashboardViewModel = dashboardViewModel,
            salesViewModel = salesViewModel,
            reportViewModel = reportViewModel,
            profileViewModel = profileViewModel,
            designTokens = designTokens,
            configurationViewModel = configurationViewModel
        )
    } else {
        ExpandedLayout(
            mainViewModel = mainViewModel,
            mainUIState = mainUIState,
            inventoryUIState = inventoryUIState,
            debtViewModel = debtViewModel,
            windowSizeClass = windowSizeClass,
            onTabSelected = mainViewModel::onTabSelected,
            inventoryViewModel = inventoryViewModel,
            navigationTo = mainViewModel::navigateTo,
            dashboardViewModel = dashboardViewModel,
            salesViewModel = salesViewModel,
            reportViewModel = reportViewModel,
            profileViewModel = profileViewModel,
            designTokens = designTokens,
            configurationViewModel = configurationViewModel
        )
    }

    when (visibleDialog) {
        DashBoardOption.CustomLayout -> {}
        DashBoardOption.DownloadReports -> {}
        DashBoardOption.TopSellingProducts -> {
            DialogActionShared(onDismissRequest = { mainViewModel.dismissDialog() }, content = {
                TopSellingProductsDialogContent(
                    products = topSellingProducts, onClose = {
                        mainViewModel.dismissDialog()
                    }, designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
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


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompactLayout(
    mainViewModel: MainViewModel,
    mainUIState: MainUIState,
    inventoryUIState: InventoryUIState,
    windowSizeClass: WindowSizeClass,
    scrollBehavior: TopAppBarScrollBehavior,
    modifier: Modifier = Modifier,
    onTabSelected: (MainTab) -> Unit,
    navigateTo: (String) -> Unit,
    debtViewModel: DebtViewModel,
    inventoryViewModel: InventoryViewModel,
    dashboardViewModel: DashboardViewModel,
    salesViewModel: SalesViewModel,
    reportViewModel: ReportViewModel,
    profileViewModel: ProfileViewModel,
    designTokens: DesignTokens,
    configurationViewModel: ConfigurationViewModel
) {

    Scaffold(
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        containerColor = appBackgroundColor,
        topBar = {
            MainTopBar(
                mainViewModel = mainViewModel,
                debtViewModel = debtViewModel,
                selectedTab = mainUIState.selectedTab,
                scrollBehavior = scrollBehavior,
                navigationTo = navigateTo,
                designTokens = designTokens
            )
        },
        bottomBar = {
            MainBottomNavigation(
                selectedTab = mainUIState.selectedTab,
                onTabSelected = onTabSelected,
                designTokens = designTokens
            )
        },
        floatingActionButton = {
            MainFabForTab(
                inventoryUIState = inventoryUIState,
                selectedTab = mainUIState.selectedTab,
                onAdd = {
                    when (mainUIState.selectedTab) {
                        INVENTORY -> {
                            if (inventoryUIState.tab == TabField.PRODUCT) {
                                inventoryViewModel.setFieldNull(TabField.PRODUCT)
                                navigateTo(AppScreen.AddProduct.route)
                            } else {
                                inventoryViewModel.setFieldNull(TabField.STOCK)
                                navigateTo(AppScreen.AddStockScreen.route)
                            }
                        }

                        SALES -> {
                            salesViewModel.resetForNewSale()
                            navigateTo(AppScreen.AddSalesScreen.route)
                        }

                        DEBT -> {
                            debtViewModel.showDialog(handledButtonDebt = HandledButtonDebt.ADD)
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
            debtViewModel = debtViewModel,
            windowSizeClass = windowSizeClass,
            selectedTab = mainUIState.selectedTab,
            mainViewModel = mainViewModel,
            inventoryViewModel = inventoryViewModel,
            dashboardViewModel = dashboardViewModel,
            salesViewModel = salesViewModel,
            reportViewModel = reportViewModel,
            profileViewModel = profileViewModel,
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            designTokens = designTokens,
            configurationViewModel = configurationViewModel
        )
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpandedLayout(
    windowSizeClass: WindowSizeClass,
    modifier: Modifier = Modifier,
    onTabSelected: (MainTab) -> Unit,
    navigationTo: (String) -> Unit,
    inventoryViewModel: InventoryViewModel,
    mainViewModel: MainViewModel,
    mainUIState: MainUIState,
    inventoryUIState: InventoryUIState,
    debtViewModel: DebtViewModel,
    dashboardViewModel: DashboardViewModel,
    salesViewModel: SalesViewModel,
    reportViewModel: ReportViewModel,
    profileViewModel: ProfileViewModel,
    designTokens: DesignTokens,
    configurationViewModel: ConfigurationViewModel
) {
    var expanded by remember { mutableStateOf(value = false) }
    val showLine = when (mainUIState.selectedTab) {
        DASHBOARD, INVENTORY, SALES, DEBT, REPORTS, CONFIGURATION -> true
        PROFILE -> false
    }


    Column(
        modifier = modifier
            .fillMaxSize()
            .background(color = appBackgroundColor)
    ) {
        Row(modifier = Modifier.fillMaxSize()) {
            MainContent(
                debtViewModel = debtViewModel,
                inventoryViewModel = inventoryViewModel,
                selectedTab = mainUIState.selectedTab,
                mainViewModel = mainViewModel,
                dashboardViewModel = dashboardViewModel,
                salesViewModel = salesViewModel,
                reportViewModel = reportViewModel,
                profileViewModel = profileViewModel,
                windowSizeClass = windowSizeClass,
                modifier = Modifier
                    .windowInsetsPadding(insets = WindowInsets.safeDrawing)
                    .weight(weight = 1f)
                    .fillMaxHeight(),
                designTokens = designTokens,
                configurationViewModel = configurationViewModel
            )
            NavigationSideBar(
                designTokens = designTokens,
                mainUIState = mainUIState,
                onTabSelected = onTabSelected,
                header = {
                    Column(
                        modifier = Modifier
                            .windowInsetsPadding(insets = WindowInsets.statusBars)
                            .padding(top = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(space = 5.dp)
                    ) {
                        when (mainUIState.selectedTab) {
                            DASHBOARD, INVENTORY -> {
                                Box {
                                    IconButton(onClick = { expanded = !expanded }) {
                                        Icon(
                                            imageVector = Icons.Filled.Menu,
                                            contentDescription = "Buscar",
                                            modifier = Modifier.size(designTokens.components.bottomBarIconSize)
                                        )
                                    }

                                    DropdownMenu(
                                        expanded = expanded,
                                        onDismissRequest = { expanded = false },
                                        shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing),
                                        containerColor = appBackgroundColor,
                                        tonalElevation = 6.dp,
                                        shadowElevation = 4.dp,
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outlineVariant
                                        ),
                                        offset = DpOffset(
                                            x = (-80).dp,
                                            y = (-40).dp
                                        ),

                                        ) {
                                        GetOptionByScreen(
                                            selectedTab = mainUIState.selectedTab,
                                            onItemClick = { option ->
                                                mainViewModel.showDialogShared(option = option)
                                                expanded = false
                                            },
                                            navigationTo = navigationTo,
                                            designTokens = designTokens
                                        )
                                    }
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

                            DEBT -> {}
                            SALES -> {
                                IconButton(onClick = {
                                    mainViewModel.navigateTo(route = AppScreen.ReceiptScreen.route)
                                }) {
                                    Image(
                                        painter = painterResource(resource = Res.drawable.ic_receipt),
                                        contentDescription = "Gastos",
                                        colorFilter = ColorFilter.tint(color = Color.Gray),
                                        modifier = Modifier.size(size = designTokens.components.bottomBarIconSize)
                                    )
                                }
                            }

                            else -> {}
                        }
                        MainFabForTab(
                            isRail = true,
                            inventoryUIState = inventoryUIState,
                            selectedTab = mainUIState.selectedTab,
                            onAdd = {
                                when (mainUIState.selectedTab) {
                                    INVENTORY -> {
                                        if (inventoryUIState.tab == TabField.PRODUCT) {
                                            mainViewModel.navigateTo(route = AppScreen.AddProduct.route)
                                        } else {
                                            inventoryViewModel.setFieldNull(TabField.STOCK)
                                            mainViewModel.navigateTo(route = AppScreen.AddStockScreen.route)
                                        }
                                    }

                                    SALES -> {
                                        salesViewModel.resetForNewSale()
                                        mainViewModel.navigateTo(route = AppScreen.AddSalesScreen.route)
                                    }


                                    DEBT -> {
                                        debtViewModel.showDialog(handledButtonDebt = HandledButtonDebt.ADD)
                                    }
                                    CONFIGURATION -> {}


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
                                thickness = DividerDefaults.Thickness,
                                color = Color(0xFFE5E7EB)
                            )
                        }
                    }
                }
            )
        }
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
        ),
        BottomNavItem(
            tab = CONFIGURATION,
            icon = rememberVectorPainter(Icons.Default.Settings),
            label = "Configuración",
            contentDescription = "Configuración"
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
            .width(width = 90.dp)
            .fillMaxHeight()
            .background(color = MaterialTheme.colorScheme.inverseSurface),
        header = header,
        containerColor = bottomNavBackground,
        windowInsets = WindowInsets(left = 0.dp, top = 0.dp, right = 0.dp, bottom = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(state = scrollState),
            verticalArrangement = Arrangement.spacedBy(space = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            navItems.forEach { item ->
                val isSelected = mainUIState.selectedTab == item.tab
                NavigationRailItem(
                    modifier = Modifier
                        .bringIntoViewRequester(
                            bringIntoViewRequester = requesters
                                .getValue(key = item.tab)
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
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.5.sp,
                            color = if (isSelected) navItemActiveColor else navItemInactiveColor,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    },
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
    windowSizeClass: WindowSizeClass,
    mainViewModel: MainViewModel,
    inventoryViewModel: InventoryViewModel,
    debtViewModel: DebtViewModel,
    dashboardViewModel: DashboardViewModel,
    salesViewModel: SalesViewModel,
    reportViewModel: ReportViewModel,
    profileViewModel: ProfileViewModel,
    designTokens: DesignTokens,
    configurationViewModel: ConfigurationViewModel
) {
    when (selectedTab) {
        DEBT -> DebtScreen(
            mainViewModel = mainViewModel,
            modifier = modifier,
            windowSizeClass = windowSizeClass,
            debtViewModel = debtViewModel
        )

        DASHBOARD -> DashboardScreen(
            modifier = modifier,
            dashboardViewModel = dashboardViewModel,
            designTokens = designTokens
        )

        INVENTORY -> InventoryScreen(
            modifier = modifier,
            windowSizeClass = windowSizeClass,
            mainViewModel = mainViewModel,
            inventoryViewModel = inventoryViewModel
        )

        SALES -> SalesScreen(
            modifier = modifier,
            windowSizeClass = windowSizeClass,
            mainViewModel = mainViewModel,
            salesViewModel = salesViewModel
        )

        REPORTS -> ReportsScreen(
            modifier = modifier,
            windowSizeClass = windowSizeClass,
            reportViewModel = reportViewModel
        )


        PROFILE -> ProfileScreen(
             modifier = modifier,
             windowSizeClass = windowSizeClass,
             profileViewModel = profileViewModel
        )

        CONFIGURATION -> ConfigurationScreen(
            configurationViewModel = configurationViewModel,
            modifier = modifier,
            designTokens = designTokens
        )
    }

}

