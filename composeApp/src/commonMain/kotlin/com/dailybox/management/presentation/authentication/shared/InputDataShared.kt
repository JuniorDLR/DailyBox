package com.dailybox.management.presentation.authentication.shared

import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.graphics.vector.ImageVector

data class InputDataShared(
    val value: String,
    val placeholder: String,
    val warningError: String? = null,
    val isPassword: Boolean = false,
    val icon: ImageVector,
    val isLoading: Boolean,
    val onValueChange: (String) -> Unit,
    val keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    val keyboardActions: KeyboardActions = KeyboardActions.Default
)