package com.dailybox.management.util

import android.icu.text.DecimalFormat

actual object NumberFormatter {
    actual fun formatCurrency(amount: Double): String {
        val formatter = DecimalFormat("0.00")
        return formatter.format(amount)
    }
}