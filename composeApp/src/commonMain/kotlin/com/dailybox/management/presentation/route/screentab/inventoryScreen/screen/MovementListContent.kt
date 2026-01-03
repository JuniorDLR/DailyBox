package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.runtime.Composable
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
expect fun MovementListContent(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass,
    inventoryUIState: InventoryUIState,
    filteredProducts: List<ProductWithUnits>,
    filteredCount: Int,
    designTokens: DesignTokens
)
