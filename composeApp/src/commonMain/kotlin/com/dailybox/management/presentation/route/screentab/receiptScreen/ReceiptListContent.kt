package com.dailybox.management.presentation.route.screentab.receiptScreen

import androidx.compose.runtime.Composable
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
expect fun ReceiptListContent(
    viewModel: ReceiptViewModel,
    designTokens: DesignTokens,
    onAdd: () -> Unit,
    onBackClick: () -> Unit,
    headerContent: @Composable () -> Unit
)
