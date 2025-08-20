package com.dailybox.management.utils

import android.icu.text.DecimalFormat

actual object NumberFormatter {
    actual fun formatCurrency(amount: Double): String {
        val formatter = DecimalFormat("0.00")
        return formatter.format(amount)
    }
}