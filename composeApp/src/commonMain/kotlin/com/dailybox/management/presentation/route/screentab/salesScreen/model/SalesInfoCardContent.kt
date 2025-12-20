package com.dailybox.management.presentation.route.screentab.salesScreen.model

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.dailybox.management.presentation.theme.DesignTokens

data class SalesInfoCardContent(
    val modifier: Modifier = Modifier,
    val designTokens: DesignTokens,
    val title: String,
    val titleColor: Color = Color.Unspecified,
    val description: String,
    val descriptionColor: Color = Color.Unspecified,
    val backgroundColor: Color,
    val borderColor: Color,
    val icon: ImageVector? = null,
    val iconTint: Color = Color.Unspecified,
    val showDetailsButton: Boolean = false,
    val detailsButtonTextColor: Color = Color.Unspecified,
    val onDetailsClick: () -> Unit = {},
    val showCheckbox: Boolean = false,
    val checkboxChecked: Boolean = false,
    val checkboxEnabled: Boolean = true,
    val onCheckboxChange: (Boolean) -> Unit = {},
    val checkboxCheckedColor:Color = Color.Unspecified
)