package com.dailybox.management.presentation.authentication.shared

import androidx.compose.ui.graphics.vector.ImageVector

data class InputDataShared(
    val value: String,
    val placeholder: String,
    val warningError: String? = null,
    val isPassword: Boolean = false,
    val icon: ImageVector,
    val isLoading: Boolean,
    val onValueChange: (String) -> Unit
)