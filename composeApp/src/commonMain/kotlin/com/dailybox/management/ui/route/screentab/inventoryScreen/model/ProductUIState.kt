package com.dailybox.management.ui.route.screentab.inventoryScreen.model

data class ProductUIState(
    val productName: String = "",
    val productNameError: String? = null,
    val volume: String = "",
    val volumeError: String? = null,
    val amountOfCase: String = "",
    val amountOfCaseError: String? = null,
    val unitPrice: String = "",
    val unitPriceError: String? = null,
    val casePrice: String = "",
    val casePriceError: String? = null,
    val productError: ProductError = ProductError.Pdl,
    val uiDialogState: DialogState = DialogState()
)

sealed class ProductError {
    object Pdl : ProductError()
    object Loading : ProductError()
}

data class DialogState(
    val tab: TabField = TabField.PRODUCT,
    val dialog: ShowDialog = ShowDialog.None
)
sealed class ShowDialog {
    data object None : ShowDialog()
    data object ProductDialog : ShowDialog()
    data object StockDialog : ShowDialog()
}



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

