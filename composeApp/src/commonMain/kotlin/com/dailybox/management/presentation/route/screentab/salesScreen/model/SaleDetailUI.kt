package com.dailybox.management.presentation.route.screentab.salesScreen.model

data class SaleDetailUI(
    val id: Long,
    val total: Double,
    val saleDate: String,
    val clientName: String?,
    val saleType: String,
    val isPaid: Boolean,
    val products: List<ProductDetailUI>
)

data class ProductDetailUI(
    val productName: String,
    val unit: String,
    val quantity: Int,
    val unitPrice: Double,
    val totalPrice: Double
)
