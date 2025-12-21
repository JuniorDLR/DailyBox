package com.dailybox.management.util

import java.text.DecimalFormat

actual object NumberFormatter {
    actual fun formatCurrency(amount: Double): String {
        val symbols = java.text.DecimalFormatSymbols(java.util.Locale.US)
        symbols.groupingSeparator = ','
        symbols.decimalSeparator = '.'
        val formatter = DecimalFormat("#,##0.00", symbols)
        return formatter.format(amount)
    }
}