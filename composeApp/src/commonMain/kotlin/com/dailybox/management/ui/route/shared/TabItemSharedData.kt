package com.dailybox.management.ui.route.shared

import androidx.compose.ui.graphics.painter.Painter

data class TabItemShared(
    val isSelected: Boolean = false,
    val textTab: String = "",
    val iconTab: Painter? = null,
    val onClick: () -> Unit
)
