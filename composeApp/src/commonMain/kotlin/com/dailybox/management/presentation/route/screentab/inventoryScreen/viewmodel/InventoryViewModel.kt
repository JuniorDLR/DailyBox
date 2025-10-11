package com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.inventory.InventoryUseCase
import com.dailybox.management.domain.product.model.ProductModel
import com.dailybox.management.domain.product.usecase.ProductUseCase
import com.dailybox.management.domain.stock.StockUseCase
import com.dailybox.management.domain.stock.model.StockModel
import com.dailybox.management.domain.unit.model.UnitModel
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ChipMovement
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField.*
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.StockField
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
    private val inventoryUseCase: InventoryUseCase,
    private val stockUseCase: StockUseCase
) : ViewModel() {

    private val _inventoryUIState = MutableStateFlow(value = InventoryUIState())
    val inventoryUIState: StateFlow<InventoryUIState> = _inventoryUIState


    private val allProducts: Flow<List<ProductWithUnits>> = inventoryUseCase.getProductWithUnits()
    private val allStock: Flow<List<ProductWithStock>> = inventoryUseCase.getProductWithStocks()


    val filteredStocks: StateFlow<List<ProductWithStock>> = combine(
        flow = allStock,
        flow2 = inventoryUIState.map { it.searchByName }) { stocks, q ->
        val query = q.trim()
        if (query.isBlank()) {
            stocks
        } else {
            stocks.filter { filterStock ->
                val searchableText = listOf(
                    filterStock.product.name,
                    filterStock.product.measure
                ).joinToString(separator = " ")
                searchableText.contains(other = query, ignoreCase = false)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )


    val filteredProducts: StateFlow<List<ProductWithUnits>> = combine(
        flow = allProducts,
        flow2 = inventoryUIState.map { it.searchByName }) { products, q ->
        val query = q.trim()
        if (query.isBlank()) {
            products
        } else {
            products.filter {
                val searchableText = listOf(
                    it.product.name, it.product.measure
                ).joinToString(separator = " ")
                searchableText.contains(other = query, ignoreCase = true)
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            _inventoryUIState.update { inventoryUIState ->
                inventoryUIState.copy(
                    productUIState = inventoryUIState.productUIState.copy(
                        uiState = UiState.LOADING
                    ), stockUiState = inventoryUIState.stockUiState.copy(
                        uiState = UiState.LOADING
                    ), movementUiState = inventoryUIState.movementUiState.copy(
                        uiState = UiState.LOADING
                    )
                )
            }
            delay(timeMillis = 2000)

            // Recolectar productos
            launch {
                allProducts.collect { products ->
                    _inventoryUIState.update { current ->
                        current.copy(
                            productUIState = current.productUIState.copy(
                                uiState = if (products.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                            )
                        )
                    }
                }
            }

            // Recolectar stock
            launch {
                allStock.collect { stockItems ->
                    _inventoryUIState.update { current ->
                        current.copy(
                            stockUiState = current.stockUiState.copy(
                                uiState = if (stockItems.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                            )
                        )
                    }
                }
            }

            /*
            *
            *  // Recolectar movimientos
             launch {
                 allMovements.collect { movements ->
                     _inventoryUIState.update { current ->
                         current.copy(
                             movementUiState = if (movements.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                         )
                     }
                 }
             }
            * */
        }
    }


    fun onFieldValueStockChanged(field: StockField, value: String) {
        _inventoryUIState.update { currentState ->
            when (field) {
                StockField.TOTAL_PURCHASE -> currentState.copy(
                    stockUiState = currentState.stockUiState.copy(
                        stockFields = currentState.stockUiState.stockFields.copy(
                            totalPurchasePrice = value
                        )
                    )
                )

                StockField.AMOUNT_PURCHASE -> {
                    currentState.copy(
                        stockUiState = currentState.stockUiState.copy(
                            stockFields = currentState.stockUiState.stockFields.copy(
                                quantityUnitPerBox = value
                            )
                        )
                    )
                }

                StockField.ID_PRODUCT -> {
                    currentState.copy(
                        stockUiState = currentState.stockUiState.copy(
                            idProduct = value.toLong()
                        )
                    )
                }
            }

        }

    }

    fun onFieldValueProductChange(field: ProductField, value: String) {

        _inventoryUIState.update { currentState ->
            when (field) {
                PRODUCT_NAME -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            productName = value, productNameError = null
                        )
                    )
                )

                VOLUME -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            measure = value, measureError = null
                        )
                    )
                )

                AMOUNT_OF_CASE -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            quantityUnits = value, amountOfCaseError = null
                        )
                    )
                )


                UNIT_PRICE -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            unitPrice = value, unitPriceError = null
                        )
                    )
                )

                CASE_PRICE -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            casePrice = value, casePriceError = null
                        )
                    )
                )
            }
        }

    }

    fun selectChipMovement(chipMovement: ChipMovement) {
        _inventoryUIState.update { movementUIState ->
            movementUIState.copy(
                movementUiState = movementUIState.movementUiState.copy(
                    selectedChipMovement = chipMovement
                ),
            )
        }
    }

    fun selectContentTab(tabField: TabField) {
        _inventoryUIState.update { inventoryUIState ->
            inventoryUIState.copy(
                productUIState = inventoryUIState.productUIState.copy(
                    tab = tabField
                )
            )
        }
    }


    fun savedProduct(
        isUpdate: Boolean, onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            val currentState = _inventoryUIState.value.productUIState

            val idProduct = currentState.idProduct
            val isUpdate = currentState.isUpdate
            val idUnitForUnity = currentState.idUnitForUnity
            val idUnitForCase = currentState.idUnitForCase
            val productName = currentState.productFields.productName
            val measure = currentState.productFields.measure
            val quantityUnits = currentState.productFields.quantityUnits
            val unitPrice = currentState.productFields.unitPrice
            val casePrice = currentState.productFields.casePrice
            val unitsToInsert = mutableListOf<UnitModel>()

            handleProcess(
                isLoading = ProcessState.Loading, field = HandleProcessField.PRODUCT
            )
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
                _inventoryUIState.update { inventoryUIState ->
                    inventoryUIState.copy(
                        productUIState = inventoryUIState.productUIState.copy(
                            productFields = inventoryUIState.productUIState.productFields.copy(
                                productNameError = newProductNameError,
                                measureError = newVolumeError,
                                amountOfCaseError = newAmountOfCaseError,
                                unitPriceError = newUnitPriceError,
                                casePriceError = newCasePriceError,
                            ), processState = ProcessState.Idle
                        )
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
                    name = productName.trim().lowercase(),
                    measure = measure.trim().lowercase()
                )
                if (isUpdate) {
                    productUseCase.updateProductWithUnits(
                        productId = idProduct ?: 0,
                        productModel = productModel,
                        units = unitsToInsert

                    )
                } else {
                    productUseCase.insertProductWithUnits(
                        productModel = productModel, unitModel = unitsToInsert
                    )
                }
                successFlag(isActionSuccessful = true)   // Mostrar que la acción fue exitosa
                delay(timeMillis = 2000)                 // Mantener visible el estado de éxito
                successFlag(isActionSuccessful = false)  // Ocultar el mensaje de éxito
                handleProcess(
                    isLoading = ProcessState.Idle, field = HandleProcessField.PRODUCT
                )                                        // Terminar el estado de carga
                unitsToInsert.clear()                    // Limpiar lista de unidades
                setFieldNull()                           // Resetear campos
                onSuccess()                              // Llamar callback de éxito final


            } catch (e: Exception) {
                _inventoryUIState.update { inventoryUIState ->
                    inventoryUIState.copy(
                        productUIState = inventoryUIState.productUIState.copy(
                            processState = ProcessState.Idle,
                            productFields = inventoryUIState.productUIState.productFields.copy(
                                productNameError = "Campo duplicado en la base de datos",
                                measureError = "Campo duplicado en la base de datos",
                            )

                        )
                    )
                }
            }
        }
    }

    fun successFlag(isActionSuccessful: Boolean) {
        _inventoryUIState.update { inventoryUIState ->
            inventoryUIState.copy(
                productUIState = inventoryUIState.productUIState.copy(
                    isActionSuccessful = isActionSuccessful
                )
            )
        }
    }

    fun enableUpdate(isUpdate: Boolean) {
        _inventoryUIState.update { inventoryUIState ->
            inventoryUIState.copy(
                productUIState = inventoryUIState.productUIState.copy(
                    isUpdate = isUpdate
                )
            )
        }
    }

    fun handleProcess(
        field: HandleProcessField,
        isLoading: ProcessState = ProcessState.Idle,
    ) {
        when (field) {
            HandleProcessField.NONE -> {}
            HandleProcessField.PRODUCT -> {
                _inventoryUIState.update { inventoryUIState ->
                    inventoryUIState.copy(
                        productUIState = inventoryUIState.productUIState.copy(
                            processState = isLoading,
                            productFields = inventoryUIState.productUIState.productFields.copy(
                                productNameError = null,
                                measureError = null,
                                amountOfCaseError = null,
                                unitPriceError = null,
                                casePriceError = null,
                            )
                        )
                    )
                }
            }

            HandleProcessField.STOCK -> {
                _inventoryUIState.update { inventoryUIState ->
                    inventoryUIState.copy(
                        stockUiState = inventoryUIState.stockUiState.copy(
                            processState = isLoading,
                            stockFields = inventoryUIState.stockUiState.stockFields.copy(
                                idProductError = null,
                                quantityUnitPerBoxError = null,
                                totalPurchasePriceError = null,
                                purchaseDateError = null
                            )
                        )
                    )
                }
            }
        }

    }

    fun setFieldNull() {
        _inventoryUIState.update { inventoryUIState ->
            inventoryUIState.copy(
                productUIState = inventoryUIState.productUIState.copy(
                    productFields = inventoryUIState.productUIState.productFields.copy(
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
                    ), processState = ProcessState.Idle, tab = TabField.PRODUCT
                ),
                stockUiState = inventoryUIState.stockUiState.copy(
                    stockFields = inventoryUIState.stockUiState.stockFields.copy(
                        idProductError = null,
                        quantityUnitPerBox = "",
                        quantityUnitPerBoxError = null,
                        totalPurchasePrice = "",
                        totalPurchasePriceError = null,
                        generalError = null
                    )
                )
            )
        }
    }

    fun onFieldSearchChange(name: String, isClick: Boolean = false) {
        viewModelScope.launch {

            var idProduct: Long? = null
            var stockAvailable = 0

            if (isClick) {
                val searchByName = name.trim()
                val nameSub = searchByName.substringBeforeLast(" ").trim().lowercase()
                val measureSub = searchByName.substringAfterLast(" ").trim().lowercase()

                idProduct = stockUseCase.getIdProductById(name = nameSub, measure = measureSub)

                if (idProduct != null) {
                    stockAvailable = stockUseCase.getTotalStockForProduct(idProduct) ?: 0
                }
            }

            _inventoryUIState.update { inventoryUIState ->
                inventoryUIState.copy(
                    searchByName = name,
                    stockUiState = inventoryUIState.stockUiState.copy(
                        idProduct = idProduct,
                        onResultClick = name,
                        stockAvailable = stockAvailable
                    )
                )

            }
        }
    }


    fun restoreToField(idProduct: Long) {
        viewModelScope.launch {
            inventoryUseCase.getProductById(idProduct = idProduct)?.let { productWithUnits ->
                val unitData = productWithUnits.units.find { u -> u.unitType == "Unidad" }
                val caseData = productWithUnits.units.find { u -> u.unitType == "Cajilla" }

                _inventoryUIState.update { inventoryUIState ->
                    inventoryUIState.copy(
                        productUIState = inventoryUIState.productUIState.copy(
                            idUnitForUnity = unitData?.idUnit,
                            idUnitForCase = caseData?.idUnit,
                            idProduct = idProduct,
                            productFields = inventoryUIState.productUIState.productFields.copy(
                                productName = productWithUnits.product.name,
                                measure = productWithUnits.product.measure,
                                quantityUnits = caseData?.quantityUnits?.toString() ?: "0",
                                unitPrice = unitData?.sellingPrice?.toString() ?: "0.0",
                                casePrice = caseData?.sellingPrice?.toString() ?: "0.0",
                            )
                        )
                    )
                }
            }
        }
    }


    fun addStock(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = _inventoryUIState.value.stockUiState
            val onResultClick = currentState.onResultClick.trim()


            val name = onResultClick.substringBeforeLast(" ").trim().lowercase()
            val measure = onResultClick.substringAfterLast(" ").trim().lowercase()


            val idProduct = stockUseCase.getIdProductById(name = name, measure = measure)

            handleProcess(isLoading = ProcessState.Loading, field = HandleProcessField.STOCK)
            delay(timeMillis = 2000)


            val quantityError =
                if (currentState.stockFields.quantityUnitPerBox.isBlank()) "Campo vacío" else null
            val priceError =
                if (currentState.stockFields.totalPurchasePrice.isBlank()) "Campo vacío" else null
            val productError = if (idProduct == null) "Debes seleccionar un producto" else null

            val hasError = listOfNotNull(quantityError, priceError, productError).isNotEmpty()

            if (hasError) {
                _inventoryUIState.update {
                    it.copy(
                        stockUiState = it.stockUiState.copy(
                            stockFields = it.stockUiState.stockFields.copy(
                                quantityUnitPerBoxError = quantityError,
                                totalPurchasePriceError = priceError,
                                idProductError = productError
                            ),
                            processState = ProcessState.Idle
                        )
                    )
                }
                return@launch
            }


            val quantity = currentState.stockFields.quantityUnitPerBox.toIntOrNull()
            val price = currentState.stockFields.totalPurchasePrice.toDoubleOrNull()

            if (quantity == null || price == null) {
                _inventoryUIState.update {
                    it.copy(
                        stockUiState = it.stockUiState.copy(
                            stockFields = it.stockUiState.stockFields.copy(
                                quantityUnitPerBoxError = if (quantity == null) "Valor numérico inválido" else null,
                                totalPurchasePriceError = if (price == null) "Valor numérico inválido" else null
                            )
                        )
                    )
                }
                return@launch
            }


            try {
                val stockModel = StockModel(
                    idStock = 0,
                    idProduct = idProduct!!,
                    quantityUnitPerBox = quantity,
                    purchaseDate = currentState.stockFields.purchaseDate,
                    totalPurchasePrice = price
                )
                stockUseCase.insertProductWithStock(stockModel = stockModel)
                setFieldNull()
                onSuccess()

            } catch (e: Exception) {
                _inventoryUIState.update {
                    it.copy(
                        stockUiState = it.stockUiState.copy(
                            stockFields = it.stockUiState.stockFields.copy(
                                generalError = "Error al guardar el stock. Intenta nuevamente."
                            )
                        )
                    )
                }
            } finally {
                handleProcess(isLoading = ProcessState.Idle, field = HandleProcessField.STOCK)
            }
        }
    }
}