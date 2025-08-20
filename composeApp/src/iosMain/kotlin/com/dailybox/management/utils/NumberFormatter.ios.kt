package com.dailybox.management.utils

import platform.Foundation.NSNumber
import platform.Foundation.NSNumberFormatter
import platform.Foundation.NSNumberFormatterDecimalStyle
import platform.Foundation.NSString
import platform.Foundation.stringWithFormat

actual object NumberFormatter {
    actual fun formatCurrency(amount: Double): String {
        val formatter = NSNumberFormatter()
        formatter.numberStyle = NSNumberFormatterDecimalStyle
        formatter.minimumFractionDigits = 2u
        formatter.maximumFractionDigits = 2u
        return formatter.stringFromNumber(NSNumber(double = amount)) ?: NSString.stringWithFormat("%.2f", amount)
    }
}