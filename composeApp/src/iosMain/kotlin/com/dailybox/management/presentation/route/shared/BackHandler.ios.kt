package com.dailybox.management.presentation.route.shared

import androidx.compose.runtime.Composable

@Composable
actual fun BackHandler(enabled: Boolean, onBack: () -> Unit) {
    // No-op for iOS as system gesture handling is different
}
