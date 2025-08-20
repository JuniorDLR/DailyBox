package com.dailybox.management.utils


expect object NumberFormatter {
    fun formatCurrency(amount: Double): String
}