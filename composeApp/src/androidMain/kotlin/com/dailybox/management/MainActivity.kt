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
import com.dailybox.management.ui.login.LoginScreen
import com.dailybox.management.ui.signup.SignUpScreen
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


            NavHost(navController = navController, startDestination = "Login") {
                composable("Login") {
                    LoginScreen(
                        widthSizeClass = widthSizeClass,
                        onRegisterClicked = {
                            navController.navigate("SignUp")
                        }
                    )


                }
                composable(route = "SignUp") {
                    SignUpScreen(
                        onLoginClicked = {
                            navController.navigate("Login")
                        },

                    )
                }
            }

        }
    }
}
