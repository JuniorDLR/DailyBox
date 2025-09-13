package com.dailybox.management.util

actual object Platform {
    actual val isIos: Boolean
        get() = true
    actual val isAndroid: Boolean
        get() = false
}