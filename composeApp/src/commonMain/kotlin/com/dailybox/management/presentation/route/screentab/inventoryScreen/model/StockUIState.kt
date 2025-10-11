package com.dailybox.management.presentation.route.screentab.inventoryScreen.model


import com.dailybox.management.presentation.authentication.login.ProcessState
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime


data class StockUIState(
    val idStock: Long? = null,
    val idProduct: Long? = null,
    val onResultClick: String = "",
    val stockAvailable: Int = 0,
    val stockFields: StockFields = StockFields(),
    val uiState: UiState = UiState.LOADING,
    val processState: ProcessState = ProcessState.Idle,
    val handleProcessField: HandleProcessField = HandleProcessField.NONE
)

data class StockFields(
    val idProductError: String? = null,
    val quantityUnitPerBox: String = "",
    val quantityUnitPerBoxError: String? = null,
    val totalPurchasePrice: String = "",
    val totalPurchasePriceError: String? = null,
    val purchaseDate: LocalDateTime = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()),
    val purchaseDateError: String? = null,
    val generalError: String? = null,
)

enum class StockField {
    TOTAL_PURCHASE,
    AMOUNT_PURCHASE,
    ID_PRODUCT
}
