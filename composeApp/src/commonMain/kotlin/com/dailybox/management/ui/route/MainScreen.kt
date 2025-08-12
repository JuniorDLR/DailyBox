package com.dailybox.management.ui.route

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FabPosition
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.screentab.DashboardScreen
import com.dailybox.management.ui.route.screentab.DebtScreen
import com.dailybox.management.ui.route.screentab.InputTextProfile
import com.dailybox.management.ui.route.screentab.ProductScreen.ProductsScreen
import com.dailybox.management.ui.route.screentab.ProductScreen.model.TabState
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
    widthSizeClass: WindowWidthSizeClass
) {
    val topAppBarState = rememberTopAppBarState()
    val mainUIState by viewModel.mainViewModel.collectAsState()
    

    var localTabState by rememberSaveable { mutableStateOf(TabState.NONE) }
    

    val viewModelTabState by viewModel.tabState.collectAsState()
    if (viewModelTabState != localTabState) {
        localTabState = viewModelTabState
    }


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
                        MainTab.PRODUCTS -> viewModel.onTabAddSelected(addTabState = TabState.PRODUCT_TAB)
                        MainTab.SALES -> viewModel.onTabAddSelected(addTabState = TabState.SALES_TAB)
                        MainTab.DEBT -> viewModel.onTabAddSelected(addTabState = TabState.DEBT_TAB)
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

    when (localTabState) {
        TabState.NONE -> {}
        TabState.PRODUCT_TAB -> DialogDesign {
            localTabState = TabState.NONE
            viewModel.onTabAddSelected(addTabState = TabState.NONE)
        }

        TabState.SALES_TAB -> DialogDesign {
            localTabState = TabState.NONE
            viewModel.onTabAddSelected(addTabState = TabState.NONE)
        }

        TabState.DEBT_TAB -> DialogDesign {
            localTabState = TabState.NONE
            viewModel.onTabAddSelected(addTabState = TabState.NONE)
        }
    }
}


@Composable
fun DialogDesign(
    onDismissRequest: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true
        ),
        content = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(color = Color.White, shape = RoundedCornerShape(size = 16.dp))
                    .padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Agregar Producto",
                            fontSize = 20.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.Gray,
                            modifier = Modifier.size(size = 25.dp).clickable {
                                onDismissRequest()
                            }
                        )
                    }
                }
                item {
                    InputTextProfile(
                        modifier = Modifier.fillMaxWidth(),
                        value = "",
                        text = "Nombre del Producto",
                        placeholder = "Eje: Coca cola ",
                        onValueChange = { newValue ->

                        }
                    )
                }
                item {
                    InputTextProfile(
                        modifier = Modifier.fillMaxWidth(),
                        value = "",
                        text = "Medida (ej: 250ml, 1L)",
                        placeholder = "Eje:1L",
                        onValueChange = { newValue ->

                        }
                    )
                }
                item {
                    InputTextProfile(
                        modifier = Modifier.fillMaxWidth(),
                        value = "",
                        text = "Cantidad de Unidades por Cajilla",
                        placeholder = "Eje: 12",
                        onValueChange = { newValue ->

                        }
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
                    ) {
                        InputTextProfile(
                            modifier = Modifier.weight(weight = 1f),
                            value = "",
                            text = "Precio por unidad ($)",
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { newValue ->

                            }
                        )
                        InputTextProfile(
                            modifier = Modifier.weight(weight = 1f),
                            value = "",
                            text = "Precio por cajilla ($)",
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { newValue ->

                            }
                        )
                    }
                }
                item {
                    ButtonSharedLS(
                        buttonText = "Guardar Producto",
                        onClicked = {
                            onDismissRequest()
                        },
                        isLoading = false
                    )
                }


            }

        }
    )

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

