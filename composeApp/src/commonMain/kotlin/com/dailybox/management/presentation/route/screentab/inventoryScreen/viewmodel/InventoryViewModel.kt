package com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.inventory.model.InventoryMovementModel
import com.dailybox.management.domain.inventory.usecase.InventoryUseCase
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import com.dailybox.management.domain.product.model.ProductModel
import com.dailybox.management.domain.product.usecase.ProductUseCase
import com.dailybox.management.domain.stock.usecase.StockUseCase
import com.dailybox.management.domain.stock.model.StockModel
import com.dailybox.management.domain.unit.model.UnitModel
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ChipMovement
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.FilterMovementField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField.*
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductFields
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.StockField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime


class InventoryViewModel(
    private val productUseCase: ProductUseCase,
    private val inventoryUseCase: InventoryUseCase,
    private val stockUseCase: StockUseCase
) : ViewModel() {

    private val _inventoryUIState = MutableStateFlow(value = InventoryUIState())
    val inventoryUIState: StateFlow<InventoryUIState> = _inventoryUIState


    private val allProducts: Flow<List<ProductWithUnits>> = inventoryUseCase.getProductWithUnits()
    private val allStock: Flow<List<ProductWithStock>> = inventoryUseCase.getProductWithStocks()
    private val allMovements: Flow<List<InventoryMovementUI>> =
        inventoryUseCase.getMovementsByType(type = null)

    private val _isAdvancedFilterActive = MutableStateFlow(false)
    val isAdvancedFilterActive: StateFlow<Boolean> = _isAdvancedFilterActive


    private val _advancedFilteredMovements =
        MutableStateFlow<List<InventoryMovementUI>>(emptyList())
    val advancedFilteredMovements: StateFlow<List<InventoryMovementUI>> = _advancedFilteredMovements


    private val filteredMovement: StateFlow<List<InventoryMovementUI>> = combine(
        flow = allMovements,
        flow2 = inventoryUIState.map { it.movementUiState.selectedChipMovement },
        flow3 = inventoryUIState.map { it.movementUiState.movementFields.searchMovement }
    ) { movements, selectedChip, searchQuery ->

        val filteredByType = when (selectedChip) {
            ChipMovement.ALL -> movements
            else -> movements.filter {
                it.movementType.equals(
                    other = selectedChip.toMovementString(),
                    ignoreCase = true
                )
            }
        }

        if (searchQuery.isBlank()) {
            filteredByType
        } else {
            filteredByType.filter {
                val fullProduct = "${it.productName} ${it.productMeasure}"
                fullProduct.contains(
                    other = searchQuery,
                    ignoreCase = true
                ) || it.description.contains(
                    other = searchQuery,
                    ignoreCase = true
                ) || it.amount.toString().contains(other = searchQuery)
            }
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )

    val finalFilteredMovements: StateFlow<List<InventoryMovementUI>> =
        combine(
            flow = filteredMovement,
            flow2 = advancedFilteredMovements,
            flow3 = isAdvancedFilterActive
        ) { normal, advanced, isAdvanced ->
            if (isAdvanced) advanced else normal
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )


    val filteredCount: StateFlow<Int> = finalFilteredMovements.map { it.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = 0
        )


    val filteredStocks: StateFlow<List<ProductWithStock>> = combine(
        flow = allStock,
        flow2 = inventoryUIState.map { it.searchByName }) { stocks, q ->
        val query = q.trim()
        val validStocks = stocks.filter { it.stock.isNotEmpty() }
        if (query.isBlank()) {
            validStocks
        } else {
            validStocks.filter { filterStock ->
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

            collectUiState(flow = allProducts) { newState ->
                _inventoryUIState.update { current ->
                    current.copy(
                        productUIState = current.productUIState.copy(uiState = newState)
                    )
                }
            }

            collectUiState(flow = allStock) { newState ->
                _inventoryUIState.update { current ->
                    current.copy(
                        stockUiState = current.stockUiState.copy(uiState = newState)
                    )
                }
            }

            collectUiState(flow = allMovements) { newState ->
                _inventoryUIState.update { current ->
                    current.copy(
                        movementUiState = current.movementUiState.copy(uiState = newState)
                    )
                }
            }


        }
    }

    private fun <T> collectUiState(
        flow: Flow<List<T>>,
        updateUiState: (UiState) -> Unit
    ) {
        viewModelScope.launch {
            flow.collect { items ->
                val newState = if (items.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                updateUiState(newState)
            }
        }
    }

    fun onFieldValueSearchMovementChanged(newValue: String) {
        _inventoryUIState.update { currentState ->
            currentState.copy(
                movementUiState = currentState.movementUiState.copy(
                    movementFields = currentState.movementUiState.movementFields.copy(
                        searchMovement = newValue
                    )
                )
            )
        }


    }

    fun onFieldValueStockChanged(field: StockField, value: String) {
        _inventoryUIState.update { currentState ->
            when (field) {
                StockField.TOTAL_PURCHASE -> currentState.copy(
                    stockUiState = currentState.stockUiState.copy(
                        stockFields = currentState.stockUiState.stockFields.copy(
                            totalPurchasePrice = value,
                            totalPurchasePriceError = null
                        )
                    )
                )

                StockField.AMOUNT_PURCHASE -> {
                    currentState.copy(
                        stockUiState = currentState.stockUiState.copy(
                            stockFields = currentState.stockUiState.stockFields.copy(
                                quantityUnitPerBox = value,
                                quantityUnitPerBoxError = null
                            )
                        )
                    )
                }

                StockField.ID_PRODUCT -> {
                    currentState.copy(
                        stockUiState = currentState.stockUiState.copy(
                            idProduct = value.toLong()
                        ),
                    )
                }

                StockField.DESCRIPTION -> {
                    currentState.copy(
                        stockUiState = currentState.stockUiState.copy(
                            stockFields = currentState.stockUiState.stockFields.copy(
                                adjustDescription = value,
                                adjustDescriptionError = null
                            )
                        )
                    )
                }
            }

        }

    }

    fun onFieldValueFilterChange(newValue: String, fieldMovement: FilterMovementField) {
        _inventoryUIState.update { currentState ->
            when (fieldMovement) {
                FilterMovementField.NONE -> currentState
                FilterMovementField.FROM_DATE -> {
                    currentState.copy(
                        movementUiState = currentState.movementUiState.copy(
                            movementFields = currentState.movementUiState.movementFields.copy(
                                fromDate = newValue
                            )
                        )
                    )
                }

                FilterMovementField.TO_DATE -> {
                    currentState.copy(
                        movementUiState = currentState.movementUiState.copy(
                            movementFields = currentState.movementUiState.movementFields.copy(
                                toDate = newValue
                            )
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
                            productName = value,
                            productNameError = null
                        )
                    )
                )

                VOLUME -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            measure = value,
                            measureError = null
                        )
                    )
                )

                AMOUNT_OF_CASE -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            quantityUnits = value,
                            amountOfCaseError = null
                        )
                    )
                )


                UNIT_PRICE -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            unitPrice = value,
                            unitPriceError = null
                        )
                    )
                )

                CASE_PRICE -> currentState.copy(
                    productUIState = currentState.productUIState.copy(
                        productFields = currentState.productUIState.productFields.copy(
                            casePrice = value,
                            casePriceError = null
                        )
                    )
                )
            }
        }

    }

    fun selectChipMovement(chipMovement: ChipMovement) {
        _isAdvancedFilterActive.value = false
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
                tab = tabField
            )
        }
    }


    fun upsertProduct(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val current = _inventoryUIState.value.productUIState

            handleProcess(field = HandleProcessField.PRODUCT, isLoading = ProcessState.Loading)
            delay(timeMillis = 1000)

            val validationErrors = validateProductFields(current.productFields)

            if (validationErrors.any { it.value != null }) {
                _inventoryUIState.update { state ->
                    state.copy(
                        productUIState = state.productUIState.copy(
                            productFields = state.productUIState.productFields.copy(
                                productNameError = validationErrors[PRODUCT_NAME],
                                measureError = validationErrors[VOLUME],
                                amountOfCaseError = validationErrors[AMOUNT_OF_CASE],
                                unitPriceError = validationErrors[UNIT_PRICE],
                                casePriceError = validationErrors[CASE_PRICE],
                            ),
                            processState = ProcessState.Idle
                        )
                    )
                }
                return@launch
            }


            val quantityUnits = current.productFields.quantityUnits.toInt()
            val parsedUnitPrice = current.productFields.unitPrice.toDouble()
            val parsedCasePrice = current.productFields.casePrice.toDouble()


            val unitsToInsert = mutableListOf<UnitModel>().apply {
                if (parsedUnitPrice > 0)
                    add(
                        createUnit(
                            idUnit = current.idUnitForUnity,
                            idProduct = current.idProduct,
                            type = "Unidad",
                            quantity = 1,
                            price = parsedUnitPrice
                        )
                    )

                if (parsedCasePrice > 0) add(
                    createUnit(
                        idUnit = current.idUnitForCase,
                        idProduct = current.idProduct,
                        type = "Cajilla",
                        quantity = quantityUnits,
                        price = parsedCasePrice
                    )
                )
            }

            try {
                val productModel = ProductModel(
                    idProduct = current.idProduct ?: 0,
                    name = current.productFields.productName.trim().lowercase(),
                    measure = current.productFields.measure.trim().lowercase()
                )

                if (current.isUpdate && current.idProduct != null) {
                    productUseCase.updateProductWithUnits(
                        productId = current.idProduct,
                        productModel = productModel,
                        units = unitsToInsert
                    )
                } else {
                    productUseCase.insertProductWithUnits(
                        productModel = productModel,
                        unitModel = unitsToInsert
                    )
                }
                showTemporarySuccess()
                unitsToInsert.clear()
                setFieldNull(TabField.PRODUCT)
                onSuccess()
            } catch (e: Exception) {
                _inventoryUIState.update { state ->
                    state.copy(
                        productUIState = state.productUIState.copy(
                            processState = ProcessState.Idle,
                            productFields = state.productUIState.productFields.copy(
                                productNameError = "Campo duplicado en la base de datos",
                                measureError = "Campo duplicado en la base de datos"
                            )
                        )
                    )
                }
            }
        }
    }

    private fun showTemporarySuccess(durationMillis: Long = 2000) {
        viewModelScope.launch {
            _inventoryUIState.update { state ->
                state.copy(stockUiState = state.stockUiState.copy(isActionSuccessful = true))
            }
            delay(timeMillis = durationMillis)
            _inventoryUIState.update { state ->
                state.copy(stockUiState = state.stockUiState.copy(isActionSuccessful = false))
            }
        }
    }

    private fun validateProductFields(fields: ProductFields): Map<ProductField, String?> {

        val errors = mutableMapOf<ProductField, String?>()

        errors[PRODUCT_NAME] =
            fields.productName.takeIf { it.isBlank() }?.let { "Debes ingresar un producto." }
        errors[VOLUME] =
            fields.measure.takeIf { it.isBlank() }?.let { "Debes ingresar una medida." }

        errors[AMOUNT_OF_CASE] = when {
            fields.quantityUnits.isBlank() -> "Debes ingresar la cantidad por cajilla."
            fields.quantityUnits.toIntOrNull() == null -> "La cantidad debe ser un número entero."
            fields.quantityUnits.toInt() <= 0 -> "La cantidad debe ser mayor a cero."
            else -> null
        }
        errors[UNIT_PRICE] = when {
            fields.unitPrice.isBlank() -> "Debes ingresar un precio por unidad."
            fields.unitPrice.toDoubleOrNull() == null -> "El precio por unidad debe ser un número."
            fields.unitPrice.toDouble() <= 0.0 -> "El precio por unidad debe ser mayor a cero."
            else -> null
        }
        errors[CASE_PRICE] = when {
            fields.casePrice.isBlank() -> "Debes ingresar un precio por cajilla."
            fields.casePrice.toDoubleOrNull() == null -> "El precio por cajilla debe ser un número."
            fields.casePrice.toDouble() <= 0.0 -> "El precio por cajilla debe ser mayor a cero."
            else -> null
        }

        return errors
    }


    private fun createUnit(
        idUnit: Long?,
        idProduct: Long?,
        type: String,
        quantity: Int,
        price: Double
    ) = UnitModel(
        idUnit = idUnit ?: 0,
        idProduct = idProduct ?: 0,
        unitType = type,
        quantityUnits = quantity,
        sellingPrice = price
    )

    fun enableUpdate(isUpdate: Boolean, field: HandleProcessField) {
        _inventoryUIState.update { inventoryUIState ->
            when (field) {
                HandleProcessField.NONE -> inventoryUIState
                HandleProcessField.PRODUCT -> {
                    inventoryUIState.copy(
                        productUIState = inventoryUIState.productUIState.copy(
                            isUpdate = isUpdate
                        )
                    )
                }

                HandleProcessField.STOCK -> {
                    inventoryUIState.copy(
                        stockUiState = inventoryUIState.stockUiState.copy(
                            isUpdate = isUpdate
                        )
                    )
                }
            }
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
                            processState = isLoading
                        )
                    )
                }
            }

            HandleProcessField.STOCK -> {
                _inventoryUIState.update { inventoryUIState ->
                    inventoryUIState.copy(
                        stockUiState = inventoryUIState.stockUiState.copy(
                            processState = isLoading
                        )
                    )
                }
            }
        }

    }

    fun setFieldNull(tab: TabField) {
        _inventoryUIState.update { inventoryUIState ->
            inventoryUIState.copy(
                tab = tab,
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
                    ), processState = ProcessState.Idle
                ),
                stockUiState = inventoryUIState.stockUiState.copy(
                    stockFields = inventoryUIState.stockUiState.stockFields.copy(
                        idProductError = null,
                        quantityUnitPerBox = "",
                        quantityUnitPerBoxError = null,
                        totalPurchasePrice = "",
                        totalPurchasePriceError = null,
                        generalError = null,
                        adjustDescriptionError = null,
                        adjustDescription = ""
                    ), processState = ProcessState.Idle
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


    fun restoreToField(idInventory: Long, field: HandleProcessField) {
        viewModelScope.launch {
            when (field) {

                HandleProcessField.PRODUCT -> {
                    inventoryUseCase.getProductById(idProduct = idInventory)
                        ?.let { productWithUnits ->
                            val unitData =
                                productWithUnits.units.find { u -> u.unitType == "Unidad" }
                            val caseData =
                                productWithUnits.units.find { u -> u.unitType == "Cajilla" }

                            _inventoryUIState.update { inventoryUIState ->
                                inventoryUIState.copy(
                                    productUIState = inventoryUIState.productUIState.copy(
                                        idUnitForUnity = unitData?.idUnit,
                                        idUnitForCase = caseData?.idUnit,
                                        idProduct = idInventory,
                                        productFields = inventoryUIState.productUIState.productFields.copy(
                                            productName = productWithUnits.product.name,
                                            measure = productWithUnits.product.measure,
                                            quantityUnits = caseData?.quantityUnits?.toString()
                                                ?: "0",
                                            unitPrice = unitData?.sellingPrice?.toString() ?: "0.0",
                                            casePrice = caseData?.sellingPrice?.toString() ?: "0.0",
                                        )
                                    )
                                )
                            }
                        }
                }

                HandleProcessField.STOCK -> {

                    inventoryUseCase.getStockById(idStock = idInventory)?.let { productWithStock ->

                        val quantityUnitPerBox =
                            productWithStock.stock.find { it.idStock == idInventory }?.quantityUnitPerBox
                        val totalPurchasePrice =
                            productWithStock.stock.find { it.idStock == idInventory }?.totalPurchasePrice
                        val purchaseDate =
                            productWithStock.stock.find { it.idStock == idInventory }?.purchaseDate
                        val stockAvailable =
                            productWithStock.stock.find { it.idStock == idInventory }?.quantityUnitPerBox
                        val onResultClick =
                            productUseCase.getProductNameById(idProduct = productWithStock.product.idProduct)

                        val name = onResultClick.name
                        val measure = onResultClick.measure
                        val productName = "$name $measure"

                        _inventoryUIState.update { inventoryUIState ->
                            inventoryUIState.copy(
                                stockUiState = inventoryUIState.stockUiState.copy(
                                    idStock = idInventory,
                                    onResultClick = productName,
                                    stockAvailable = stockAvailable ?: 0,
                                    stockFields = inventoryUIState.stockUiState.stockFields.copy(
                                        previousQuantityUnitPerBox = quantityUnitPerBox.toString(),
                                        quantityUnitPerBox = quantityUnitPerBox.toString(),
                                        totalPurchasePrice = totalPurchasePrice.toString(),
                                        previousTotalPurchasePrice = totalPurchasePrice.toString(),
                                        purchaseDate = purchaseDate!!,
                                    ),
                                )
                            )
                        }

                    }

                }

                HandleProcessField.NONE -> {}
            }
        }
    }


    fun upsertStock(onSuccess: () -> Unit) {
        viewModelScope.launch {


            val stockUiState = _inventoryUIState.value.stockUiState
            val movementUIState = _inventoryUIState.value.movementUiState

            val onResultClick = stockUiState.onResultClick.trim()
            val isUpdate = stockUiState.isUpdate
            val adjustDescription = stockUiState.stockFields.adjustDescription
            val quantityUnitPerBox = stockUiState.stockFields.quantityUnitPerBox
            val previousQuantityUnitPerBox = stockUiState.stockFields.previousQuantityUnitPerBox
            val previousTotalPurchasePrice = stockUiState.stockFields.previousTotalPurchasePrice
            val totalPurchasePrice = stockUiState.stockFields.totalPurchasePrice
            val name = onResultClick.substringBeforeLast(" ").trim().lowercase()
            val measure = onResultClick.substringAfterLast(" ").trim().lowercase()
            val idProduct = stockUseCase.getIdProductById(name = name, measure = measure)
            val idStock = stockUiState.idStock
            val idSale = movementUIState.idSales
            val purchaseDate = stockUiState.stockFields.purchaseDate
                ?: Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())

            handleProcess(isLoading = ProcessState.Loading, field = HandleProcessField.STOCK)
            delay(timeMillis = 1000)

            val quantityError = if (quantityUnitPerBox.isBlank()) "Campo vacío" else null
            val priceError = if (totalPurchasePrice.isBlank()) "Campo vacío" else null
            val productError = if (idProduct == null) "Debes de seleccionar un producto" else null
            val adjustDescriptionError =
                if (isUpdate && adjustDescription.isBlank()) "Campo vacío" else null

            val hasError = listOfNotNull(
                quantityError,
                priceError,
                productError,
                adjustDescriptionError
            ).isNotEmpty()

            if (hasError) {
                updateStockFieldErrors(
                    quantityError,
                    priceError,
                    productError,
                    adjustDescriptionError
                )
                handleProcess(isLoading = ProcessState.Idle, field = HandleProcessField.STOCK)
                return@launch
            }


            val quantity = quantityUnitPerBox.toIntOrNull()
            val price = totalPurchasePrice.toDoubleOrNull()
            if (quantity == null || price == null) {
                updateNumericErrors(quantity, price)
                handleProcess(isLoading = ProcessState.Idle, field = HandleProcessField.STOCK)
                return@launch
            }


            val idStockValue = if (isUpdate) {
                idStock
                    ?: run {
                        showGeneralError(generalError = "Error: el ID del stock no existe para actualizar.")
                        handleProcess(
                            isLoading = ProcessState.Idle,
                            field = HandleProcessField.STOCK
                        )
                        return@launch
                    }
            } else 0


            try {
                val movementType = isUpdate.takeIf { it }?.let { "Ajuste" } ?: "Compra"
                val stockModel = StockModel(
                    idStock = idStockValue,
                    idProduct = idProduct!!,
                    quantityUnitPerBox = quantity,
                    purchaseDate = purchaseDate,
                    totalPurchasePrice = price
                )
                val inventoryMovementEntity = InventoryMovementModel(
                    id = 0,
                    idProduct = idProduct,
                    idSale = idSale,
                    movementType = movementType,
                    amount = quantity,
                    movementDate = purchaseDate,
                    total = price,
                    description = adjustDescription.ifBlank { "Compra a Proveedor" }

                )


                if (isUpdate) {
                    val previousQuantity = previousQuantityUnitPerBox.toInt()
                    val newQuantity = quantityUnitPerBox.toInt()
                    val difference = newQuantity - previousQuantity

                    val previousPrice = previousTotalPurchasePrice.toDouble()
                    val newPrice = totalPurchasePrice.toDoubleOrNull() ?: previousPrice

                    val isQuantityChanged = previousQuantity != newQuantity
                    val isPriceChanged = previousPrice != newPrice

                    if (!isQuantityChanged && !isPriceChanged) {
                        updateStockFieldErrors(
                            quantityError = "La cantidad no puede ser la misma",
                            priceError = "El precio no puede ser el mismo",
                            productError = null,
                            adjustDescriptionError = null
                        )
                        handleProcess(
                            isLoading = ProcessState.Idle,
                            field = HandleProcessField.STOCK
                        )
                        return@launch
                    }

                    val quantityToUse = if (isQuantityChanged) newQuantity else previousQuantity
                    val priceToUse = if (isPriceChanged) newPrice else previousPrice


                    inventoryUseCase.updateStockAndInsertInventoryMovement(
                        stockEntity = stockModel.copy(
                            quantityUnitPerBox = quantityToUse,
                            totalPurchasePrice = priceToUse
                        ),
                        inventoryMovementEntity = inventoryMovementEntity.copy(
                            amount = difference,
                            total = newPrice,
                        )
                    )

                } else {
                    inventoryUseCase.insertProductWithStockAndMovement(
                        stockModel = stockModel.copy(totalPurchasePrice = totalPurchasePrice.toDouble()),
                        inventoryMovementModel = inventoryMovementEntity
                    )
                }



                showTemporarySuccess()
                setFieldNull(tab = TabField.STOCK)
                onSuccess()

            } catch (e: Exception) {
                showGeneralError(generalError = "Error al guardar el stock. Intenta nuevamente.")
                handleProcess(isLoading = ProcessState.Idle, field = HandleProcessField.STOCK)
            }
        }
    }


    fun applyFilter(onSuccess: () -> Unit) {
        val currentMovementState = _inventoryUIState.value.movementUiState
        val currentInventoryState = _inventoryUIState.value.stockUiState

        val fromDate = currentMovementState.movementFields.fromDate
        val toDate = currentMovementState.movementFields.toDate
        val movementType = currentMovementState.movementFields.movementTypeFilter.onTab
        val onResultClick = currentInventoryState.onResultClick

        viewModelScope.launch {
            try {
                _isAdvancedFilterActive.value = true

                val name = onResultClick.substringBeforeLast(" ").trim().lowercase()
                val measure = onResultClick.substringAfterLast(" ").trim().lowercase()
                val idProduct = stockUseCase.getIdProductById(name, measure)

                val fromDateLocalDateTime =
                    fromDate.takeIf { it.isNotBlank() }?.let { parseSpanishDateToLocalDateTime(it) }
                val toDateLocalDateTime =
                    toDate.takeIf { it.isNotBlank() }?.let { parseSpanishDateToLocalDateTime(it) }

                val filtered = inventoryUseCase.getFilteredMovements(
                    fromDate = fromDateLocalDateTime,
                    toDate = toDateLocalDateTime,
                    productId = idProduct,
                    movementType = movementType.takeIf { it != ChipMovement.ALL }
                        ?.toMovementString()
                ).first()

                _advancedFilteredMovements.value = filtered


                setFieldMovementNull()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun setFieldMovementNull() {
        _inventoryUIState.update { inventoryUIState ->
            inventoryUIState.copy(
                stockUiState = inventoryUIState.stockUiState.copy(
                    onResultClick = ""
                ),
                movementUiState = inventoryUIState.movementUiState.copy(

                    movementFields = inventoryUIState.movementUiState.movementFields.copy(
                        fromDate = "",
                        toDate = "",
                        movementTypeFilter = inventoryUIState.movementUiState.movementFields.movementTypeFilter.copy(
                            onTab = ChipMovement.ALL
                        )

                    )
                )
            )
        }
    }

    private fun parseSpanishDateToLocalDateTime(dateString: String): LocalDateTime? {
        return try {
            val parts = dateString.split("/")
            if (parts.size == 3) {
                val day = parts[0].toInt()
                val month = parts[1].toInt()
                val year = parts[2].toInt()

                LocalDateTime(
                    year = year,
                    monthNumber = month,
                    dayOfMonth = day,
                    hour = 0,
                    minute = 0,
                    second = 0,
                    nanosecond = 0
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    private fun showGeneralError(generalError: String) {
        _inventoryUIState.update {
            it.copy(
                stockUiState = it.stockUiState.copy(
                    stockFields = it.stockUiState.stockFields.copy(
                        generalError = generalError
                    )
                )
            )
        }
    }

    private fun updateNumericErrors(quantity: Int?, price: Double?) {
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
        }
    }


    private fun updateStockFieldErrors(
        quantityError: String?,
        priceError: String?,
        productError: String?,
        adjustDescriptionError: String?
    ) {
        _inventoryUIState.update {
            it.copy(
                stockUiState = it.stockUiState.copy(
                    stockFields = it.stockUiState.stockFields.copy(
                        quantityUnitPerBoxError = quantityError,
                        totalPurchasePriceError = priceError,
                        idProductError = productError,
                        adjustDescriptionError = adjustDescriptionError
                    )
                )
            )
        }
    }

    fun onRadioTab(onTab: ChipMovement) {
        _inventoryUIState.update { currentState ->
            currentState.copy(
                movementUiState = currentState.movementUiState.copy(
                    movementFields = currentState.movementUiState.movementFields.copy(
                        movementTypeFilter = currentState.movementUiState.movementFields.movementTypeFilter.copy(
                            onTab = onTab
                        )
                    ),
                )
            )
        }
    }
}