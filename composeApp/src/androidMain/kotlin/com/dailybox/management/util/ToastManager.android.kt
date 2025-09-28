package com.dailybox.management.util

import android.content.Context
import android.widget.Toast

actual class ToastManager(
    private val context: Context
) {
    actual fun showToast(
        message: String,
        toastDurationType: ToastDurationType
    ) {
        val duration = when (toastDurationType) {
            ToastDurationType.SHORT -> Toast.LENGTH_SHORT
            ToastDurationType.LONG -> Toast.LENGTH_LONG
        }
        Toast.makeText(context, message, duration).show()
    }
}