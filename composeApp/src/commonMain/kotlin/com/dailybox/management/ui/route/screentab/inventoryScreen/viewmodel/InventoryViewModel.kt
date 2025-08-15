package com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductError
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductField.*
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ShowDialog
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabField
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class InventoryViewModel : ViewModel() {

    private val _productUIState = MutableStateFlow(value = ProductUIState())
    val productUIState: StateFlow<ProductUIState> = _productUIState

    fun onFieldValueChange(field: ProductField, value: String) {

        _productUIState.update { currentState ->
            when (field) {
                PRODUCT_NAME ->
                    currentState.copy(
                        productName = value,
                        productNameError = null
                    )

                VOLUME ->
                    currentState.copy(
                        volume = value,
                        volumeError = null
                    )

                AMOUNT_OF_CASE ->
                    currentState.copy(
                        amountOfCase = value,
                        amountOfCaseError = null
                    )

                UNIT_PRICE ->
                    currentState.copy(
                        unitPrice = value,
                        unitPriceError = null
                    )

                CASE_PRICE ->
                    currentState.copy(
                        casePrice = value,
                        casePriceError = null
                    )
            }
        }

    }

    fun selectContentTab(tabField: TabField) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                uiDialogState = productUIState.uiDialogState.copy(
                    tab = tabField
                )
            )
        }
    }

    fun showAddDialogPI(showDialog: ShowDialog) {
        when (_productUIState.value.uiDialogState.tab) {
            TabField.PRODUCT -> {
                setFieldNull()
                _productUIState.update { productUIState ->
                    productUIState.copy(
                        uiDialogState = productUIState.uiDialogState.copy(
                            dialog = showDialog
                        )
                    )
                }
            }

            TabField.STOCK -> {
                _productUIState.update { productUIState ->
                    productUIState.copy(
                        uiDialogState = productUIState.uiDialogState.copy(
                            dialog = showDialog
                        )
                    )

                }
            }

        }
    }

    fun savedProduct(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = _productUIState.value

            handleLoading(isLoading = ProductError.Loading)
            delay(timeMillis = 2000)

            var newProductNameError: String? = null
            var newVolumeError: String? = null
            var newAmountOfCaseError: String? = null
            var newUnitPriceError: String? = null
            var newCasePriceError: String? = null

            var hasError = false

            if (currentState.productName.isBlank()) {
                newProductNameError = "Debes de ingresar un producto."
                hasError = true
            }

            if (currentState.volume.isBlank()) {
                newVolumeError = "Debes de ingresar una medida."
                hasError = true
            }

            if (currentState.amountOfCase.isBlank()) {
                newAmountOfCaseError = "Debes de ingresar la cantidad por cajilla."
                hasError = true
            } else if (currentState.amountOfCase.toIntOrNull() == null) {
                newAmountOfCaseError = "La cantidad debe ser un número entero."
                hasError = true
            } else if (currentState.amountOfCase.toInt() <= 0) {
                newAmountOfCaseError = "La cantidad debe ser mayor a cero."
                hasError = true
            }

            if (currentState.unitPrice.isBlank()) {
                newUnitPriceError = "Debes de ingresar un precio por unidad."
                hasError = true
            } else if (currentState.unitPrice.toDoubleOrNull() == null) {
                newUnitPriceError = "El precio por unidad debe ser un número."
                hasError = true
            } else if (currentState.unitPrice.toDouble() <= 0.0) {
                newUnitPriceError = "El precio por unidad debe ser mayor a cero."
                hasError = true
            }

            if (currentState.casePrice.isBlank()) {
                newCasePriceError = "Debes de ingresar un precio por cajilla."
                hasError = true
            } else if (currentState.casePrice.toDoubleOrNull() == null) {
                newCasePriceError = "El precio por cajilla debe ser un número."
                hasError = true
            } else if (currentState.casePrice.toDouble() <= 0.0) {
                newCasePriceError = "El precio por cajilla debe ser mayor a cero."
                hasError = true
            }

            if (hasError) {
                _productUIState.update { productUIState ->
                    productUIState.copy(
                        productNameError = newProductNameError,
                        volumeError = newVolumeError,
                        amountOfCaseError = newAmountOfCaseError,
                        unitPriceError = newUnitPriceError,
                        casePriceError = newCasePriceError,
                        productError = ProductError.Pdl
                    )
                }
                return@launch
            }


            val parsedAmountOfCase = currentState.amountOfCase.toInt()
            val parsedUnitPrice = currentState.unitPrice.toDouble()
            val parsedCasePrice = currentState.casePrice.toDouble()

            handleLoading(isLoading = ProductError.Pdl)
            onSuccess()
        }
    }

    fun handleLoading(isLoading: ProductError) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                productError = isLoading
            )
        }
    }

    fun setFieldNull() {
        _productUIState.update {
            it.copy(
                productName = "",
                productNameError = null,
                volume = "",
                volumeError = null,
                amountOfCase = "",
                amountOfCaseError = null,
                unitPrice = "",
                unitPriceError = null,
                casePrice = "",
                casePriceError = null,
                productError = ProductError.Pdl,
                uiDialogState = it.uiDialogState.copy(
                    dialog = ShowDialog.None
                )

            )
        }
    }
}