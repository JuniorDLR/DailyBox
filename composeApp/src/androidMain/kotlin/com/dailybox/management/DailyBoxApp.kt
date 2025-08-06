package com.dailybox.management

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dailybox.management.ui.splash.SplashScreen

@Composable
fun DailyBoxApp() {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .safeContentPadding(), contentAlignment = Alignment.Center
    ) {
        SplashScreen()

    }
}