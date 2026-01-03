package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtItem
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
expect fun FullDebtHistoryContent(
    debtViewModel: DebtViewModel,
    designTokens: DesignTokens,
    onPayClicked: (DebtItem) -> Unit,
    modifier: Modifier = Modifier
)
