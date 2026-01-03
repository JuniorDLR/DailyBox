package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.runtime.Composable
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
expect fun SalesListContent(
    salesViewModel: SalesViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    headerContent: @Composable () -> Unit
)
