package com.dailybox.management.ui.route.screentab.salesScreen

import androidx.compose.ui.graphics.painter.Painter

data class SalesTabItem(
    val isSelected: Boolean = false,
    val textTab: String = "",
    val iconTab: Painter? = null,
    val onClick: () -> Unit
)
