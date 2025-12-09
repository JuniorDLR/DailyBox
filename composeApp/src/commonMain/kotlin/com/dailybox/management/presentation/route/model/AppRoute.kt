package com.dailybox.management.presentation.route.model

import kotlinx.serialization.Serializable


sealed class AppScreen(val route: String) {
    object Login : AppScreen(route = "Login")
    object SignUp : AppScreen(route = "SignUp")

    object HomeScreen : AppScreen(route = "Home")
    object InventoryScreen : AppScreen(route = "Inventory")
    object SalesScreen : AppScreen(route = "Sales")
    object ReportsScreen : AppScreen(route = "Reports")
    object DebtScreen : AppScreen(route = "Debt")
    object ProfileScreen : AppScreen(route = "Profile")
    object AddProduct : AppScreen(route = "AddProduct")

    object AddStockScreen : AppScreen(route = "AddStock")
    object InventoryMovementScreen : AppScreen(route = "InventoryMovement")
    object DetailDebtScreen : AppScreen(route = "DetailDebt")
    object DetailSalesScreen : AppScreen(route = "DetailSales")
    object AddSalesScreen : AppScreen(route = "AddSales")
    object ReceiptScreen : AppScreen(route = "Receipt")


}

@Serializable
data class UpdateProductRoute(val idProduct: Long)

@Serializable
data class AdjustStockRoute(val idStock: Long)

@Serializable
data class DetailDebt(val idDebt: Long)


