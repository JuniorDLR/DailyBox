package com.dailybox.management

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.compose.runtime.*
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import org.jetbrains.compose.ui.tooling.preview.Preview
import com.dailybox.management.ui.authentication.login.LoginScreen
import com.dailybox.management.ui.authentication.signup.SignUpScreen
import com.dailybox.management.ui.route.mainScreen.MainScreen
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.screentab.debtScreen.DebtScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.InventoryScreen
import com.dailybox.management.ui.route.screentab.profileScreen.ProfileScreen
import com.dailybox.management.ui.route.screentab.reportScreen.ReportsScreen
import com.dailybox.management.ui.route.screentab.salesScreen.SalesScreen
import com.dailybox.management.ui.route.screentab.debtScreen.DetailDebtScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.AddProductScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.AddStockScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.InventoryMovementScreen
import com.dailybox.management.ui.route.screentab.salesScreen.AddSalesScreen
import com.dailybox.management.ui.route.screentab.salesScreen.DetailSalesScreen
import com.dailybox.management.ui.route.mainScreen.MainViewModel
import org.koin.compose.viewmodel.koinViewModel


@OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
@Composable
@Preview
fun App() {
    MaterialTheme {

        //https://developer.android.com/develop/ui/compose/components/menu?hl=es-419
        val mainViewModel: MainViewModel = koinViewModel()
        val windowSizeClass = calculateWindowSizeClass()
        val widthSizeClass = windowSizeClass.widthSizeClass
        val navController = rememberNavController()


        LaunchedEffect(Unit) {
            mainViewModel.navigationEvents.collect { route ->
                navController.navigate(route)
            }
        }
        NavHost(
            navController = navController,
            startDestination = AppScreen.HomeScreen.route
        ) {

            composable(route = AppScreen.Login.route) {
                LoginScreen(
                    widthSizeClass = widthSizeClass,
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
                    widthSizeClass = widthSizeClass,
                    onLoginClicked = {
                        navController.navigate(route = AppScreen.Login.route)
                    },
                )
            }

            composable(route = AppScreen.HomeScreen.route) {
                MainScreen(widthSizeClass = widthSizeClass, mainViewModel = mainViewModel)
            }
            composable(route = AppScreen.DebtScreen.route) {
                DebtScreen(mainViewModel = mainViewModel, widthSizeClass = widthSizeClass)
            }
            composable(route = AppScreen.InventoryScreen.route) { InventoryScreen(widthSizeClass = widthSizeClass) }
            composable(route = AppScreen.SalesScreen.route) {
                SalesScreen(
                    widthSizeClass = widthSizeClass,
                    mainViewModel = mainViewModel
                )
            }
            composable(route = AppScreen.ReportsScreen.route) { ReportsScreen(widthSizeClass = widthSizeClass) }
            composable(route = AppScreen.ProfileScreen.route) {
                ProfileScreen(
                    widthSizeClass = widthSizeClass
                )
            }
            composable(route = AppScreen.AddProduct.route) {
                AddProductScreen(
                    widthSizeClass = widthSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }
            composable(route = AppScreen.AddStockScreen.route) {
                AddStockScreen(
                    widthSizeClass = widthSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }
            composable(route = AppScreen.AddSalesScreen.route) {
                AddSalesScreen(
                    widthSizeClass = widthSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    })
            }
            composable(route = AppScreen.InventoryMovementScreen.route) {
                InventoryMovementScreen(
                    widthSizeClass = widthSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    },
                )
            }

            composable(route = AppScreen.DetailDebtScreen.route) {
                DetailDebtScreen(
                    widthSizeClass = widthSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }

            composable(route = AppScreen.DetailSalesScreen.route) {
                DetailSalesScreen(
                    widthSizeClass = widthSizeClass,
                    onBackClick = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}