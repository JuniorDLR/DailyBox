package com.dailybox.management.ui.route.screentab.ProductScreen.model

data class ProductsData(
    val id: Int = 0,
    val title: String = "",
    val volume: String = "",
    val unit: String = "",
    val case: String = ""
)

enum class TabState {
    NONE,
    PRODUCT_TAB,
    SALES_TAB,
    DEBT_TAB
}