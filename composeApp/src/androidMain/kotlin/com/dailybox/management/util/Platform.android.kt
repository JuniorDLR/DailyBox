package com.dailybox.management.util

actual object Platform {
    actual val isIos: Boolean
        get() = false
    actual val isAndroid: Boolean
        get() = true
}