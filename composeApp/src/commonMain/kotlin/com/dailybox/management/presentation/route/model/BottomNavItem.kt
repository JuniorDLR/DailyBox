package com.dailybox.management.presentation.route.model

import androidx.compose.ui.graphics.painter.Painter

data class BottomNavItem(
    val tab: MainTab,
    val icon: Painter,
    val label: String,
    val contentDescription: String? = null
)