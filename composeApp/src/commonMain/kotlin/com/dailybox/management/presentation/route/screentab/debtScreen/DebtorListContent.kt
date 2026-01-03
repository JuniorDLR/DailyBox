package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
expect fun DebtorListContent(
    debtViewModel: DebtViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    modifier: Modifier = Modifier
)
