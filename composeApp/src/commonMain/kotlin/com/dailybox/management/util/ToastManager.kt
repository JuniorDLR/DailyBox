package com.dailybox.management.util


expect class ToastManager {
    fun showToast(message: String, toastDurationType: ToastDurationType)
}

enum class ToastDurationType {
    SHORT,
    LONG
}
