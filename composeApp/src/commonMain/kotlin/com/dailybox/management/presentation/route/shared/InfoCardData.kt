package com.dailybox.management.presentation.route.shared

import org.jetbrains.compose.resources.DrawableResource

data class InfoCardData(
    val title: String,
    val badgeText: String? = null,
    val label: String,
    val value: String?,
    val extraValue: String? = null,
    val iconRes: DrawableResource? = null,
    val isActiveDebts: Boolean,
    val selectedCard: SelectedCard,
    val containerDebts: Int = 0
)


enum class SelectedCard {
    DEBT,
    SALE
}