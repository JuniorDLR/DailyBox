package com.dailybox.management.ui.route.shared

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.input.KeyboardType
import com.dailybox.management.ui.theme.DesignTokens

data class TextFieldData(
    val modifier: Modifier,
    val value: String,
    val text: String,
    val placeholder: String,
    val onValueChange: (String) -> Unit,
    val keyboardType: KeyboardType? = null,
    val isLoading: Boolean = false,
    val warningError: String? = null,
    val trailingIcon: Painter? = null,
    val designTokens: DesignTokens

)