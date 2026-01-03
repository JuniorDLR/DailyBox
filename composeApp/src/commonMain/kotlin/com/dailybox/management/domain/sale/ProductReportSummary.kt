package com.dailybox.management.domain.sale

data class ProductReportSummary(
    val productName: String,
    val measure: String,
    val quantitySold: Int,
    val totalSales: Double,
    val averageCost: Double?
) {
    val totalInvestment: Double
        get() = (averageCost ?: 0.0) * quantitySold

    val profit: Double
        get() = totalSales - totalInvestment
}
