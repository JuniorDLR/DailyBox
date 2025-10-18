package com.dailybox.management.presentation.route.shared

import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.dailybox.management.presentation.theme.DesignTokens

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
    val designTokens: DesignTokens,
    val isPassword: Boolean = false,
    val readOnly: Boolean = false,
    val isDescription: Boolean = false,
    val isDone: Boolean = false,
    val imeAction: ImeAction = ImeAction.Next,
    val onClick: () -> Unit = {},
    val isFilterMovement: Boolean = false,
)