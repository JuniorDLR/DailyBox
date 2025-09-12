package com.dailybox.management.util


expect object NumberFormatter {
    fun formatCurrency(amount: Double): String
}