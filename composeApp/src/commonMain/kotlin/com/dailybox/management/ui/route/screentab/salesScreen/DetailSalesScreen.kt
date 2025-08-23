package com.dailybox.management.ui.route.screentab.salesScreen

import androidx.compose.runtime.Composable
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen

@Composable
fun DetailSalesScreen(onBackClick: () -> Unit) {
    HandledCustomScreen(
        title = "Detalles de Venta",
        content = {},
        onBackClick = onBackClick,
        contentBody = {},
        summarySales = {}
    )
}