package com.dailybox.management.presentation.route.shared

import androidx.compose.ui.graphics.Color
import org.jetbrains.compose.resources.DrawableResource

data class InfoCardData(
    val title: String,             // Ej: "María Lopez"
    val badgeText: String,         // Ej: "1 deuda"
    val label: String,             // Ej: "Total adeudado: "
    val value: String,             // Ej: "$80.50"
    val extraValue: String? = null, // Ej: "$80.50" si es pending, o null
    val iconRes: DrawableResource,
    val iconTint: Color,
    val backgroundBox: Color
)