package com.dailybox.management

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.windowsizeclass.ExperimentalMaterial3WindowSizeClassApi
import androidx.compose.material3.windowsizeclass.calculateWindowSizeClass
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dailybox.management.ui.authentication.login.LoginScreen
import com.dailybox.management.ui.authentication.signup.SignUpScreen
import com.dailybox.management.ui.route.MainScreen
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.screentab.DebtScreen
import com.dailybox.management.ui.route.screentab.ProductsScreen
import com.dailybox.management.ui.route.screentab.ProfileScreen
import com.dailybox.management.ui.route.screentab.ReportsScreen
import com.dailybox.management.ui.route.screentab.SalesScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3WindowSizeClassApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {

            val windowSizeClass = calculateWindowSizeClass(this)
            val widthSizeClass = windowSizeClass.widthSizeClass
            val navController = rememberNavController()


            NavHost(navController = navController, startDestination = AppScreen.HomeScreen.route) {

                composable(route = AppScreen.Login.route) {
                    LoginScreen(
                        widthSizeClass = widthSizeClass,
                        onRegisterClicked = {
                            navController.navigate(route = AppScreen.SignUp.route)
                        }, onNavigateToHome = {
                            navController.navigate(route = AppScreen.HomeScreen.route){
                                popUpTo(route = AppScreen.Login.route){inclusive = true}
                                launchSingleTop = true
                            }

                        }
                    )


                }
                composable(route = AppScreen.SignUp.route) {
                    SignUpScreen(
                        onLoginClicked = {
                            navController.navigate(route = AppScreen.Login.route)
                        })
                }

                composable(route = AppScreen.HomeScreen.route) { MainScreen {} }
                composable(route = AppScreen.ProductsScreen.route) { ProductsScreen() }
                composable(route = AppScreen.SalesScreen.route) { SalesScreen() }
                composable(route = AppScreen.ReportsScreen.route) { ReportsScreen() }
                composable(route = AppScreen.DebtScreen.route) { DebtScreen() }
                composable(route = AppScreen.ProfileScreen.route) { ProfileScreen() }
            }

        }
    }
}
