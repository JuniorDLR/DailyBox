package com.dailybox.management

import androidx.compose.ui.window.ComposeUIViewController
import com.dailybox.management.di.initKoin

fun MainViewController() = ComposeUIViewController(
    configure = {
        initKoin()
    }
) {
    App()
}