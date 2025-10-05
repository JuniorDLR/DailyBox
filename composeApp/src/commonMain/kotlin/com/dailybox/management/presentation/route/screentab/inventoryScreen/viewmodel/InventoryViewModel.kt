package com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.inventory.InventoryUseCase
import com.dailybox.management.domain.product.model.ProductModel
import com.dailybox.management.domain.product.usecase.ProductUseCase
import com.dailybox.management.domain.unit.model.UnitModel
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ChipMovement
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.MovementUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField.*
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class InventoryViewModel(
    private val productUseCase: ProductUseCase,
    private val inventoryUseCase: InventoryUseCase
) : ViewModel() {

    private val _productUIState = MutableStateFlow(value = ProductUIState())
    val productUIState: StateFlow<ProductUIState> = _productUIState

    private val _movementUIState = MutableStateFlow(value = MovementUIState())
    val movementUIState: StateFlow<MovementUIState> = _movementUIState

    private val allProducts: Flow<List<ProductWithUnits>> = inventoryUseCase.getProductWithUnits()

    val filteredProducts: StateFlow<List<ProductWithUnits>> =
        combine(
            allProducts,
            productUIState.map { it.searchByName }
        ) { products, q ->
            val query = q.trim()
            if (query.isBlank()) {
                products
            } else {
                products.filter {
                    val searchableText = listOf(
                        it.product.name,
                        it.product.measure
                    ).joinToString(" ")
                    searchableText.contains(query, ignoreCase = true)
                }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    init {
        viewModelScope.launch {
            _productUIState.update { it.copy(uiState = UiState.LOADING) }
            delay(2000)

            allProducts.collect { products ->
                if (products.isEmpty()) {
                    _productUIState.update { currentState ->
                        currentState.copy(uiState = UiState.EMPTY)
                    }
                } else {
                    _productUIState.update { currentState ->
                        currentState.copy(uiState = UiState.SUCCESS)
                    }
                }
            }
        }
    }


    fun onFieldValueChange(field: ProductField, value: String) {

        _productUIState.update { currentState ->
            when (field) {
                PRODUCT_NAME ->
                    currentState.copy(
                        productFields = currentState.productFields.copy(
                            productName = value,
                            productNameError = null
                        )
                    )

                VOLUME ->
                    currentState.copy(
                        productFields = currentState.productFields.copy(
                            measure = value,
                            measureError = null
                        )
                    )

                AMOUNT_OF_CASE ->
                    currentState.copy(
                        productFields = currentState.productFields.copy(
                            quantityUnits = value,
                            amountOfCaseError = null
                        )
                    )

                UNIT_PRICE ->
                    currentState.copy(
                        productFields = currentState.productFields.copy(
                            unitPrice = value,
                            unitPriceError = null
                        )
                    )

                CASE_PRICE ->
                    currentState.copy(
                        productFields = currentState.productFields.copy(
                            casePrice = value,
                            casePriceError = null
                        )
                    )
            }
        }

    }

    fun selectChipMovement(chipMovement: ChipMovement) {
        _movementUIState.update { movementUIState ->
            movementUIState.copy(selectedChipMovement = chipMovement)
        }
    }

    fun selectContentTab(tabField: TabField) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                tab = tabField
            )
        }
    }


    fun savedProduct(
        isUpdate: Boolean,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {

            val idProduct = _productUIState.value.idProduct
            val idUnitForUnity = _productUIState.value.idUnitForUnity
            val idUnitForCase = _productUIState.value.idUnitForCase
            val currentState = _productUIState.value
            val productName = currentState.productFields.productName
            val measure = currentState.productFields.measure
            val quantityUnits = currentState.productFields.quantityUnits
            val unitPrice = currentState.productFields.unitPrice
            val casePrice = currentState.productFields.casePrice
            val unitsToInsert = mutableListOf<UnitModel>()

            handleProcess(isLoading = ProcessState.Loading)
            delay(timeMillis = 2000)

            var newProductNameError: String? = null
            var newVolumeError: String? = null
            var newAmountOfCaseError: String? = null
            var newUnitPriceError: String? = null
            var newCasePriceError: String? = null

            var hasError = false

            if (productName.isBlank()) {
                newProductNameError = "Debes de ingresar un producto."
                hasError = true
            }

            if (measure.isBlank()) {
                newVolumeError = "Debes de ingresar una medida."
                hasError = true
            }

            if (quantityUnits.isBlank()) {
                newAmountOfCaseError = "Debes de ingresar la cantidad por cajilla."
                hasError = true
            } else if (quantityUnits.toIntOrNull() == null) {
                newAmountOfCaseError = "La cantidad debe ser un número entero."
                hasError = true
            } else if (quantityUnits.toInt() <= 0) {
                newAmountOfCaseError = "La cantidad debe ser mayor a cero."
                hasError = true
            }

            if (unitPrice.isBlank()) {
                newUnitPriceError = "Debes de ingresar un precio por unidad."
                hasError = true
            } else if (unitPrice.toDoubleOrNull() == null) {
                newUnitPriceError = "El precio por unidad debe ser un número."
                hasError = true
            } else if (unitPrice.toDouble() <= 0.0) {
                newUnitPriceError = "El precio por unidad debe ser mayor a cero."
                hasError = true
            }

            if (casePrice.isBlank()) {
                newCasePriceError = "Debes de ingresar un precio por cajilla."
                hasError = true
            } else if (casePrice.toDoubleOrNull() == null) {
                newCasePriceError = "El precio por cajilla debe ser un número."
                hasError = true
            } else if (casePrice.toDouble() <= 0.0) {
                newCasePriceError = "El precio por cajilla debe ser mayor a cero."
                hasError = true
            }

            if (hasError) {
                _productUIState.update { productUIState ->
                    productUIState.copy(
                        productFields = productUIState.productFields.copy(
                            productNameError = newProductNameError,
                            measureError = newVolumeError,
                            amountOfCaseError = newAmountOfCaseError,
                            unitPriceError = newUnitPriceError,
                            casePriceError = newCasePriceError,
                        ), processState = ProcessState.Idle
                    )
                }
                return@launch
            }

            // Intentamos convertir las cadenas de texto a números (Double)
            val parsedUnitPrice = unitPrice.toDoubleOrNull()
            val parsedCasePrice = casePrice.toDoubleOrNull()

            // Definimos la validez: es válido si NO es null Y es mayor a cero
            val isUnitPriceValid = parsedUnitPrice != null && parsedUnitPrice > 0.0
            val isCasePriceValid = parsedCasePrice != null && parsedCasePrice > 0.0

            if (isUpdate && idProduct != null) {
                if (isUnitPriceValid) {
                    unitsToInsert.add(
                        UnitModel(
                            idUnit = idUnitForUnity ?: 0,
                            idProduct = idProduct,
                            unitType = "Unidad",
                            quantityUnits = 1,
                            sellingPrice = parsedUnitPrice
                        )
                    )
                }
                if (isCasePriceValid) {
                    unitsToInsert.add(
                        UnitModel(
                            idUnit = idUnitForCase ?: 0,
                            idProduct = idProduct,
                            unitType = "Cajilla",
                            quantityUnits = quantityUnits.toInt(),
                            sellingPrice = parsedCasePrice
                        )
                    )
                }
            } else {

                if (isUnitPriceValid) {
                    unitsToInsert.add(
                        UnitModel(
                            idUnit = 0,
                            idProduct = 0,
                            unitType = "Unidad",
                            quantityUnits = 1,
                            sellingPrice = parsedUnitPrice
                        )
                    )
                }

                if (isCasePriceValid) {
                    unitsToInsert.add(
                        UnitModel(
                            idUnit = 0,
                            idProduct = 0,
                            unitType = "Cajilla",
                            quantityUnits = quantityUnits.toInt(),
                            sellingPrice = parsedCasePrice
                        )
                    )
                }
            }
            try {
                val productModel = ProductModel(
                    idProduct = idProduct ?: 0,
                    name = productName,
                    measure = measure
                )
                if (_productUIState.value.isUpdate) {
                    productUseCase.updateProductWithUnits(
                        productId = idProduct ?: 0,
                        productModel = productModel,
                        units = unitsToInsert

                    )
                } else {
                    productUseCase.insertProductWithUnits(
                        productModel = productModel,
                        unitModel = unitsToInsert
                    )
                }
                successFlag(isActionSuccessful = true)   // Mostrar que la acción fue exitosa
                delay(timeMillis = 2000)                 // Mantener visible el estado de éxito
                successFlag(isActionSuccessful = false)  // Ocultar el mensaje de éxito
                handleProcess(isLoading = ProcessState.Idle) // Terminar el estado de carga
                unitsToInsert.clear()                    // Limpiar lista de unidades
                setFieldNull()                           // Resetear campos
                onSuccess()                              // Llamar callback de éxito final


            } catch (e: Exception) {
                _productUIState.update { productUIState ->
                    productUIState.copy(
                        processState = ProcessState.Idle,
                        productFields = productUIState.productFields.copy(
                            productNameError = "Campo duplicado en la base de datos",
                            measureError = "Campo duplicado en la base de datos",
                        )
                    )
                }
            }
        }
    }

    fun successFlag(isActionSuccessful: Boolean) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                isActionSuccessful = isActionSuccessful
            )
        }
    }

    fun enableUpdate(isUpdate: Boolean) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                isUpdate = isUpdate
            )
        }
    }

    fun handleProcess(
        isLoading: ProcessState = ProcessState.Idle,
    ) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                processState = isLoading,
                productFields = productUIState.productFields.copy(
                    productNameError = null,
                    measureError = null,
                    amountOfCaseError = null,
                    unitPriceError = null,
                    casePriceError = null,
                )
            )
        }
    }

    fun setFieldNull() {
        _productUIState.update { productUIState ->
            productUIState.copy(
                productFields = productUIState.productFields.copy(
                    productName = "",
                    productNameError = null,
                    measure = "",
                    measureError = null,
                    quantityUnits = "",
                    amountOfCaseError = null,
                    unitPrice = "",
                    unitPriceError = null,
                    casePrice = "",
                    casePriceError = null,
                ),
                processState = ProcessState.Idle,
                tab = TabField.PRODUCT

            )
        }
    }

    fun onFieldSearchChange(name: String) {
        _productUIState.update { productUIState ->
            productUIState.copy(
                searchByName = name
            )

        }
    }

    fun restoreToField(idProduct: Long) {
        viewModelScope.launch {
            inventoryUseCase.getProductById(idProduct = idProduct)?.let { productWithUnits ->
                val unitData = productWithUnits.units.find { u -> u.unitType == "Unidad" }
                val caseData = productWithUnits.units.find { u -> u.unitType == "Cajilla" }

                _productUIState.update { productUIState ->
                    productUIState.copy(
                        idUnitForUnity = unitData?.idUnit,
                        idUnitForCase = caseData?.idUnit,
                        idProduct = idProduct,
                        productFields = productUIState.productFields.copy(
                            productName = productWithUnits.product.name,
                            measure = productWithUnits.product.measure,
                            quantityUnits = caseData?.quantityUnits?.toString() ?: "0",
                            unitPrice = unitData?.sellingPrice?.toString() ?: "0.0",
                            casePrice = caseData?.sellingPrice?.toString() ?: "0.0",
                        )
                    )
                }
            }
        }
    }
}