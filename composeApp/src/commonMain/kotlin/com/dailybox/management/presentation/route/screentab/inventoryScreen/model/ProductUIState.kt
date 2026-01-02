package com.dailybox.management.presentation.route.screentab.inventoryScreen.model

import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.authentication.login.ProcessState

data class ProductUIState(
    val idProduct: Long? = null,
    val idUnitForUnity: Long? = null,
    val idUnitForCase: Long? = null,
    val productFields: ProductFields = ProductFields(),
    val processState: ProcessState = ProcessState.Idle,
    val isActionSuccessful: Boolean = false,
    val isUpdate: Boolean = false,
    val items: List<ProductWithUnits> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
    val uiState: UiState = UiState.LOADING
)

data class ProductFields(
    val productName: String = "",
    val productNameError: String? = null,
    val measure: String = "",
    val measureError: String? = null,
    val quantityUnits: String = "", //Cantidad por cajilla
    val amountOfCaseError: String? = null,
    val unitPrice: String = "", //Precio por unidad
    val unitPriceError: String? = null,
    val casePrice: String = "",//Precio por cajilla
    val casePriceError: String? = null,
)


enum class ProductField {
    PRODUCT_NAME,
    VOLUME,
    AMOUNT_OF_CASE,
    UNIT_PRICE,
    CASE_PRICE
}

enum class TabField {
    PRODUCT,
    STOCK
}

