package com.dailybox.management

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.dailybox.management.presentation.authentication.login.LoginScreen
import com.dailybox.management.presentation.authentication.signup.SignUpScreen
import com.dailybox.management.presentation.route.mainScreen.MainScreen
import com.dailybox.management.presentation.route.model.AppScreen
import com.dailybox.management.presentation.route.screentab.debtScreen.DebtScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.InventoryScreen
import com.dailybox.management.presentation.route.screentab.profileScreen.ProfileScreen
import com.dailybox.management.presentation.route.screentab.reportScreen.ReportsScreen
import com.dailybox.management.presentation.route.screentab.salesScreen.SalesScreen
import com.dailybox.management.presentation.route.screentab.debtScreen.DetailDebtScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.AddProductScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.AddStockScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.InventoryMovementScreen
import com.dailybox.management.presentation.route.screentab.salesScreen.AddSalesScreen
import com.dailybox.management.presentation.route.screentab.salesScreen.DetailSalesScreen
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.AdjustStockRoute
import com.dailybox.management.presentation.route.model.DetailDebt
import com.dailybox.management.presentation.route.model.DetailSalesRoute
import com.dailybox.management.presentation.route.model.UpdateProductRoute
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.screentab.receiptScreen.ReceiptScreen
import org.koin.compose.viewmodel.koinViewModel
import com.dailybox.management.presentation.authentication.login.LoginViewModel
import com.dailybox.management.presentation.authentication.signup.SigUpViewModel
import com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel.DashboardViewModel
import com.dailybox.management.presentation.route.screentab.profileScreen.ProfileViewModel
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import com.dailybox.management.presentation.route.screentab.configurationScreen.viewmodel.ConfigurationViewModel


@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
@Preview
fun App() {
    MaterialTheme {

        //https://developer.android.com/develop/ui/compose/components/menu?hl=es-419
        val mainViewModel: MainViewModel = koinViewModel()
        val inventoryViewModel: InventoryViewModel = koinViewModel()
        val debtViewModel: DebtViewModel = koinViewModel()
        val loginViewModel: LoginViewModel = koinViewModel()
        val sigUpViewModel: SigUpViewModel = koinViewModel()
        val dashboardViewModel: DashboardViewModel = koinViewModel()
        val profileViewModel: ProfileViewModel = koinViewModel()
        val reportViewModel: ReportViewModel = koinViewModel()
        val salesViewModel: SalesViewModel = koinViewModel()
        val receiptViewModel: ReceiptViewModel = koinViewModel()
        val configurationViewModel: ConfigurationViewModel = koinViewModel()
        val windowSizeClass = calculateWindowSizeClass()
        val navController = rememberNavController()


        LaunchedEffect(Unit) {
            mainViewModel.navigationEvents.collect { route ->
                when (route) {
                    is String -> {
                        if (route == AppScreen.Login.route) {
                            navController.navigate(route) {
                                popUpTo(AppScreen.HomeScreen.route) { inclusive = true }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(route)
                        }
                    }

                    else -> {
                        navController.navigate(route)
                    }
                }
            }
        }

        NavHost(
            navController = navController,
            startDestination = AppScreen.Login.route
        ) {

            composable(route = AppScreen.Login.route) {
                LoginScreen(
                    windowSizeClass = windowSizeClass,
                    loginViewModel = loginViewModel,
                    onRegisterClicked = {
                        navController.navigate(route = AppScreen.SignUp.route)
                    }, onNavigateToHome = {
                        navController.navigate(route = AppScreen.HomeScreen.route) {
                            popUpTo(route = AppScreen.Login.route) { inclusive = true }
                            launchSingleTop = true
                        }

                    }
                )


            }
            composable(route = AppScreen.SignUp.route) {
                SignUpScreen(
                    windowSizeClass = windowSizeClass,
                    sigUpViewModel = sigUpViewModel,
                    onLoginClicked = {
                        navController.navigate(route = AppScreen.Login.route)
                    },
                )
            }

            composable(route = AppScreen.HomeScreen.route) {
                MainScreen(
                    windowSizeClass = windowSizeClass,
                    mainViewModel = mainViewModel,
                    inventoryViewModel = inventoryViewModel,
                    debtViewModel = debtViewModel,
                    dashboardViewModel = dashboardViewModel,
                    salesViewModel = salesViewModel,
                    reportViewModel = reportViewModel,
                    profileViewModel = profileViewModel,
                    configurationViewModel = configurationViewModel
                )
            }
            composable(route = AppScreen.DebtScreen.route) {
                DebtScreen(
                    mainViewModel = mainViewModel,
                    windowSizeClass = windowSizeClass,
                    debtViewModel = debtViewModel
                )
            }
            composable(route = AppScreen.InventoryScreen.route) {
                InventoryScreen(
                    windowSizeClass = windowSizeClass,
                    mainViewModel = mainViewModel,
                    inventoryViewModel = inventoryViewModel
                )
            }
            composable(route = AppScreen.SalesScreen.route) {
                SalesScreen(
                    windowSizeClass = windowSizeClass,
                    mainViewModel = mainViewModel,
                    salesViewModel = salesViewModel
                )
            }
            composable(route = AppScreen.ReportsScreen.route) { ReportsScreen(windowSizeClass = windowSizeClass, reportViewModel = reportViewModel) }
            composable(route = AppScreen.ProfileScreen.route) {
                ProfileScreen(windowSizeClass = windowSizeClass, profileViewModel = profileViewModel)
            }
            composable(route = AppScreen.AddProduct.route) {
                AddProductScreen(
                    windowSizeClass = windowSizeClass,
                    inventoryViewModel = inventoryViewModel,
                    onBackClick = { navController.popBackStack() }
                )
            }
            composable(route = AppScreen.AddStockScreen.route) {
                AddStockScreen(
                    windowSizeClass = windowSizeClass,
                    inventoryViewModel = inventoryViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }
            composable(route = AppScreen.AddSalesScreen.route) {
                AddSalesScreen(
                    windowSizeClass = windowSizeClass,
                    salesViewModel = salesViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    })
            }
            composable(route = AppScreen.InventoryMovementScreen.route) {
                InventoryMovementScreen(
                    windowSizeClass = windowSizeClass,
                    inventoryViewModel = inventoryViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }

            composable(route = AppScreen.DetailDebtScreen.route) {
                DetailDebtScreen(
                    debtViewModel = debtViewModel,
                    windowSizeClass = windowSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }

            composable<DetailSalesRoute> { backStackEntry ->
                val route: DetailSalesRoute = backStackEntry.toRoute()
                DetailSalesScreen(
                    saleId = route.idSale,
                    windowSizeClass = windowSizeClass,
                    salesViewModel = salesViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    },
                    onEditClick = { id ->
                        salesViewModel.prepareEdit(id)
                        navController.navigate(AppScreen.AddSalesScreen.route)
                    }
                )
            }

            composable(route = AppScreen.ReceiptScreen.route) {
                ReceiptScreen(
                    windowSizeClass = windowSizeClass,
                    receiptViewModel = receiptViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<DetailDebt> { backStackEntry ->
                val debtId: DetailDebt = backStackEntry.toRoute()
                DetailDebtScreen(
                    debtId = debtId,
                    windowSizeClass = windowSizeClass,
                    debtViewModel = debtViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<UpdateProductRoute> { backStackEntry ->
                val productId: UpdateProductRoute = backStackEntry.toRoute()
                AddProductScreen(
                    productId = productId,
                    windowSizeClass = windowSizeClass,
                    inventoryViewModel = inventoryViewModel,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable<AdjustStockRoute> { backStackEntry ->
                val idStock: AdjustStockRoute = backStackEntry.toRoute()
                AddStockScreen(
                    idStock = idStock,
                    inventoryViewModel = inventoryViewModel,
                    windowSizeClass = windowSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )

            }
        }
    }
}