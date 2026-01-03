package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
expect fun ProductListContent(
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    mainViewModel: MainViewModel,
    expandedProductName: String?,
    onExpandChange: (String?) -> Unit,
    productListState: LazyListState
)
