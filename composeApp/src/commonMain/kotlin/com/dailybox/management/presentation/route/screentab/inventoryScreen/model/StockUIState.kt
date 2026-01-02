package com.dailybox.management.presentation.route.screentab.inventoryScreen.model


import com.dailybox.management.presentation.authentication.login.ProcessState
import kotlinx.datetime.LocalDateTime


data class StockUIState(
    val idStock: Long? = null,
    val idProduct: Long? = null,
    val isUpdate: Boolean = false,
    val onResultClick: String = "",
    val stockAvailable: Int = 0,
    val isActionSuccessful: Boolean = false,
    val stockFields: StockFields = StockFields(),
    val items: List<com.dailybox.management.data.relations.ProductWithStock> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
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
    val purchaseDate: LocalDateTime? = null,
    val purchaseDateError: String? = null,
    val generalError: String? = null,
    val adjustDescription: String = "",
    val adjustDescriptionError: String? = null,
    val previousQuantityUnitPerBox: String = "",
    val previousTotalPurchasePrice: String = "",

)

enum class StockField {
    TOTAL_PURCHASE,
    AMOUNT_PURCHASE,
    ID_PRODUCT,
    DESCRIPTION
}
