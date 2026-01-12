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
import com.dailybox.management.domain.inventory.model.MovementConstants
import com.dailybox.management.util.DateUtils
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField.*
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductFields
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.StockField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import com.dailybox.management.util.DefaultPaginator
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
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged

class InventoryViewModel(
    private val productUseCase: ProductUseCase,
    private val inventoryUseCase: InventoryUseCase,
    private val stockUseCase: StockUseCase
) : ViewModel() {

    private val _inventoryUIState = MutableStateFlow(value = InventoryUIState())
    val inventoryUIState: StateFlow<InventoryUIState> = _inventoryUIState

    @OptIn(ExperimentalCoroutinesApi::class)
    val productPagingFlow: Flow<PagingData<ProductWithUnits>> =
        inventoryUIState.map { it.searchByName }
            .distinctUntilChanged()
            .flatMapLatest { query ->
                productUseCase.getProductsPager(query.ifBlank { null }).flow
            }
            .cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    val stockPagingFlow: Flow<PagingData<ProductWithStock>> =
        inventoryUIState.map { it.searchByName }
            .distinctUntilChanged()
            .flatMapLatest { query ->
                inventoryUseCase.getStocksPager(query.ifBlank { null }).flow
            }
            .cachedIn(viewModelScope)

    @OptIn(ExperimentalCoroutinesApi::class)
    val movementPagingFlow: Flow<PagingData<InventoryMovementUI>> =
        inventoryUIState.map {
            Pair(
                it.movementUiState,
                it.stockUiState.idProduct
            )
        }
            .distinctUntilChanged()
            .flatMapLatest { (movementState, idProduct) ->
                val chip = movementState.selectedChipMovement
                val fields = movementState.movementFields
                val movementTypeFilter = fields.movementTypeFilter.onTab

                fun ChipMovement.toType(): String? = when (this) {
                    ChipMovement.SALES -> MovementConstants.MOVEMENT_TYPE_SALE
                    ChipMovement.PURCHASE -> MovementConstants.MOVEMENT_TYPE_PURCHASE
                    ChipMovement.ADJUST -> MovementConstants.MOVEMENT_TYPE_ADJUST
                    else -> null
                }

                val type = if (movementTypeFilter != ChipMovement.ALL) {
                    movementTypeFilter.toType()
                } else if (chip != ChipMovement.ALL) {
                    chip.toType()
                } else null

                val fromDate = if (fields.fromDate.isNotBlank()) DateUtils.parseSpanishDateToLocalDateTime(fields.fromDate) else null
                val toDate = if (fields.toDate.isNotBlank()) DateUtils.parseSpanishDateToLocalDateTime(fields.toDate) else null

                val prodId = if (idProduct != 0L) idProduct else null

                inventoryUseCase.getMovementsPagingFlow(
                    fromDate = fromDate,
                    toDate = toDate,
                    productId = prodId,
                    movementType = type
                )
            }
            .cachedIn(viewModelScope)




    private val allProducts: StateFlow<List<ProductWithUnits>> = inventoryUseCase.getProductWithUnits()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val searchQuery: Flow<String> = _inventoryUIState.map { it.stockUiState.onResultClick }

    val filteredProducts: StateFlow<List<ProductWithUnits>> = combine(
        allProducts,
        searchQuery
    ) { products: List<ProductWithUnits>, query: String ->
        if (query.isBlank()) products
        else products.filter {
            it.product.name.contains(query, ignoreCase = true) ||
                    it.product.measure.contains(query, ignoreCase = true)
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val filteredCount: StateFlow<Int> = _inventoryUIState.map { it.movementUiState.items.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = 0
        )

    private val productPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _inventoryUIState.update { it.copy(productUIState = it.productUIState.copy(isLoading = isLoading)) }
        },
        onRequest = { nextOffset ->
            try {
                val query = inventoryUIState.value.searchByName
                Result.success(productUseCase.getProductsManualPaged(20, nextOffset, query))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { productList: List<ProductWithUnits> ->
            inventoryUIState.value.productUIState.items.size + productList.size
        },
        onError = { throwable: Throwable? ->
            _inventoryUIState.update { state: InventoryUIState ->
                state.copy(productUIState = state.productUIState.copy(error = throwable?.message))
            }
        },
        onSuccess = { newProducts: List<ProductWithUnits>, nextKey: Int ->
            _inventoryUIState.update { state: InventoryUIState ->
                val currentItems = state.productUIState.items
                state.copy(
                    productUIState = state.productUIState.copy(
                        items = currentItems + newProducts,
                        endReached = newProducts.size < 20,
                        uiState = if (currentItems.isEmpty() && newProducts.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                    )
                )
            }
        }
    )

    private val stockPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _inventoryUIState.update { it.copy(stockUiState = it.stockUiState.copy(isLoading = isLoading)) }
        },
        onRequest = { nextOffset ->
            try {
                val query = inventoryUIState.value.searchByName
                Result.success(inventoryUseCase.getStocksManualPaged(20, nextOffset, query))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { stockList: List<ProductWithStock> ->
            inventoryUIState.value.stockUiState.items.size + stockList.size
        },
        onError = { throwable: Throwable? ->
            _inventoryUIState.update { state: InventoryUIState ->
                state.copy(stockUiState = state.stockUiState.copy(error = throwable?.message))
            }
        },
        onSuccess = { newStocks: List<ProductWithStock>, nextKey: Int ->
            _inventoryUIState.update { state: InventoryUIState ->
                val currentItems = state.stockUiState.items
                state.copy(
                    stockUiState = state.stockUiState.copy(
                        items = currentItems + newStocks,
                        endReached = newStocks.size < 20,
                        uiState = if (currentItems.isEmpty() && newStocks.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                    )
                )
            }
        }
    )

    private val movementPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _inventoryUIState.update { it.copy(movementUiState = it.movementUiState.copy(isLoading = isLoading)) }
        },
        onRequest = { nextOffset ->
            try {
                val state = inventoryUIState.value.movementUiState
                val query = state.movementFields.searchMovement
                val chip = state.selectedChipMovement
                val fromDateStr = state.movementFields.fromDate
                val toDateStr = state.movementFields.toDate
                val movementTypeFilter = state.movementFields.movementTypeFilter.onTab
                
                // If idProduct is set in the state from the drop-down, use it
                val idProduct = inventoryUIState.value.stockUiState.idProduct

                val fromDate = fromDateStr.takeIf { it.isNotBlank() }?.let { DateUtils.parseSpanishDateToLocalDateTime(it) }
                val toDate = toDateStr.takeIf { it.isNotBlank() }?.let { DateUtils.parseSpanishDateToLocalDateTime(it) }

                Result.success(
                    inventoryUseCase.getMovementsPaginated(
                        limit = 20,
                        offset = nextOffset,
                        fromDate = fromDate,
                        toDate = toDate,
                        productId = idProduct,
                        movementType = if (movementTypeFilter != ChipMovement.ALL) {
                            movementTypeFilter.toMovementString()
                        } else if (chip != ChipMovement.ALL) {
                            chip.toMovementString()
                        } else null
                    )
                )
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { movementList: List<InventoryMovementUI> ->
            inventoryUIState.value.movementUiState.items.size + movementList.size
        },
        onError = { throwable: Throwable? ->
            _inventoryUIState.update { state: InventoryUIState ->
                state.copy(movementUiState = state.movementUiState.copy(error = throwable?.message))
            }
        },
        onSuccess = { newMovements: List<InventoryMovementUI>, nextKey: Int ->
            _inventoryUIState.update { state: InventoryUIState ->
                val currentItems = state.movementUiState.items
                state.copy(
                    movementUiState = state.movementUiState.copy(
                        items = currentItems + newMovements,
                        endReached = newMovements.size < 20,
                        uiState = if (currentItems.isEmpty() && newMovements.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                    )
                )
            }
        }
    )


    fun loadNextProducts() {
        val uiState = inventoryUIState.value.productUIState
        if (uiState.isLoading || uiState.endReached) return
        viewModelScope.launch { productPaginator.loadNextItems() }
    }

    fun loadNextStocks() {
        val uiState = inventoryUIState.value.stockUiState
        if (uiState.isLoading || uiState.endReached) return
        viewModelScope.launch { stockPaginator.loadNextItems() }
    }

    fun loadNextMovements() {
        val uiState = inventoryUIState.value.movementUiState
        if (uiState.isLoading || uiState.endReached) return
        viewModelScope.launch { movementPaginator.loadNextItems() }
    }

    private fun resetProductPagination() {
        _inventoryUIState.update { it.copy(productUIState = it.productUIState.copy(items = emptyList(), endReached = false)) }
        productPaginator.reset()
        loadNextProducts()
    }

    private fun resetStockPagination() {
        _inventoryUIState.update { it.copy(stockUiState = it.stockUiState.copy(items = emptyList(), endReached = false)) }
        stockPaginator.reset()
        loadNextStocks()
    }

    private fun resetMovementPagination() {
        _inventoryUIState.update { it.copy(movementUiState = it.movementUiState.copy(items = emptyList(), endReached = false)) }
        movementPaginator.reset()
        loadNextMovements()
    }

    init {
        loadNextProducts()
        loadNextStocks()
        loadNextMovements()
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
        resetMovementPagination()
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

        _inventoryUIState.update { movementUIState ->
            movementUIState.copy(
                movementUiState = movementUIState.movementUiState.copy(
                    selectedChipMovement = chipMovement
                ),
            )
        }
        resetMovementPagination()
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
                val msg = if (current.isUpdate) "Producto actualizado" else "Producto agregado"
                showProductSuccess(msg)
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

    private fun showProductSuccess(message: String) {
        viewModelScope.launch {
            _inventoryUIState.update { state ->
                state.copy(productUIState = state.productUIState.copy(successMessage = message))
            }
            delay(timeMillis = 2000)
            _inventoryUIState.update { state ->
                state.copy(productUIState = state.productUIState.copy(successMessage = null))
            }
        }
    }

    private fun showStockSuccess(message: String) {
        viewModelScope.launch {
            _inventoryUIState.update { state ->
                state.copy(stockUiState = state.stockUiState.copy(successMessage = message))
            }
            delay(timeMillis = 2000)
            _inventoryUIState.update { state ->
                state.copy(stockUiState = state.stockUiState.copy(successMessage = null))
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
                searchByName = "",
                productUIState = inventoryUIState.productUIState.copy(
                    isUpdate = false,
                    idProduct = null,
                    idUnitForUnity = null,
                    idUnitForCase = null,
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
                    isUpdate = false,
                    idStock = 0L,
                    idProduct = null,
                    onResultClick = "",
                    stockAvailable = 0,
                    stockFields = inventoryUIState.stockUiState.stockFields.copy(
                        idProductError = null,
                        quantityUnitPerBox = "",
                        quantityUnitPerBoxError = null,
                        totalPurchasePrice = "",
                        totalPurchasePriceError = null,
                        generalError = null,
                        adjustDescriptionError = null,
                        adjustDescription = "",
                        purchaseDate = null,
                        previousQuantityUnitPerBox = "",
                        previousTotalPurchasePrice = ""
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
            resetProductPagination()
            resetStockPagination()
        }
    }


    fun restoreToField(idInventory: Long, field: HandleProcessField) {
        viewModelScope.launch {
            when (field) {

                HandleProcessField.PRODUCT -> {
                    inventoryUseCase.getProductById(idProduct = idInventory)
                        ?.let { productWithUnits ->
                            val unitData = productWithUnits.units.find { u -> u.unitType == "Unidad" }
                            val caseData = productWithUnits.units.find { u -> u.unitType == "Cajilla" }

                            _inventoryUIState.update { inventoryUIState ->
                                inventoryUIState.copy(
                                    productUIState = inventoryUIState.productUIState.copy(
                                        idUnitForUnity = unitData?.idUnit,
                                        idUnitForCase = caseData?.idUnit,
                                        idProduct = idInventory,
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

                HandleProcessField.STOCK -> {

                    inventoryUseCase.getStockById(idStock = idInventory)?.let { productWithStock ->

                        val stockList = productWithStock.stock
                        val quantityUnitPerBox = stockList.sumOf { it.quantityUnitPerBox }
                        val totalPurchasePrice = stockList.sumOf { it.totalPurchasePrice }
                        
                        // We use the first one for date, or just any valid one.
                        val primaryStock = stockList.find { it.idStock == idInventory } ?: stockList.firstOrNull()
                        val purchaseDate = primaryStock?.purchaseDate

                        val stockAvailable = stockList.sumOf { it.quantityUnitPerBox }
                        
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
                                    stockAvailable = stockAvailable,
                                    stockFields = inventoryUIState.stockUiState.stockFields.copy(
                                        previousQuantityUnitPerBox = quantityUnitPerBox.toString(),
                                        quantityUnitPerBox = quantityUnitPerBox.toString(),
                                        totalPurchasePrice = totalPurchasePrice.toString(),
                                        previousTotalPurchasePrice = totalPurchasePrice.toString(),
                                        purchaseDate = purchaseDate ?: DateUtils.now(),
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
            val purchaseDate = stockUiState.stockFields.purchaseDate ?: DateUtils.now()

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
                val movementType = isUpdate.takeIf { it }?.let { MovementConstants.MOVEMENT_TYPE_ADJUST } ?: MovementConstants.MOVEMENT_TYPE_PURCHASE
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


                    inventoryUseCase.consolidateStocks(idProduct = idProduct, idStockToKeep = idStockValue)
                    
                    inventoryUseCase.updateStockAndInsertInventoryMovement(
                        stockModel = stockModel.copy(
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



                val msg = if (isUpdate) "Stock actualizado" else "Stock agregado"
                showStockSuccess(msg)
                setFieldNull(tab = TabField.STOCK)
                resetStockPagination()
                onSuccess()

            } catch (e: Exception) {
                showGeneralError(generalError = "Error al guardar el stock. Intenta nuevamente.")
                handleProcess(isLoading = ProcessState.Idle, field = HandleProcessField.STOCK)
            }
        }
    }


    fun applyFilter(onSuccess: () -> Unit) {
        resetMovementPagination()
        onSuccess()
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