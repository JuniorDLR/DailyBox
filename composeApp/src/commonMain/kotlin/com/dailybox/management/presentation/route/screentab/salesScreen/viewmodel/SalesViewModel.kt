package com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.data.relations.SaleWithClient
import com.dailybox.management.domain.inventory.usecase.InventoryUseCase
import com.dailybox.management.domain.sale.SaleModel
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.domain.saleDetail.SaleDetailUseCase
import com.dailybox.management.domain.saleDetail.SalesDetailModel
import com.dailybox.management.presentation.route.screentab.salesScreen.model.FilterSaleField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SaleField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesType
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesUIState
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SelectedChipSales
import com.dailybox.management.presentation.route.screentab.salesScreen.model.TypeOfUnit
import com.dailybox.management.presentation.route.screentab.salesScreen.model.ValidateField
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.datetime.LocalDateTime
import com.dailybox.management.util.DateUtils
import com.dailybox.management.util.DefaultPaginator

import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest

class SalesViewModel(
    private val saleUseCase: SaleUseCase,
    private val inventoryUseCase: InventoryUseCase,
    private val salesDetailUseCase: SaleDetailUseCase,

) : ViewModel() {


    private val _salesUIState = MutableStateFlow(value = SalesUIState())
    val salesUIState: StateFlow<SalesUIState> = _salesUIState

    private val allProducts: Flow<List<ProductWithUnits>> = inventoryUseCase.getProductWithUnits()
    private val allDebts: Flow<List<DebtorEntity>> = saleUseCase.searchDebtorsByFullName(null)

    private val dateFilter: StateFlow<Pair<String, String>> = salesUIState.map {
        Pair(it.fromDate, it.toDate)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = Pair("", "")
    )
    
    @OptIn(ExperimentalCoroutinesApi::class)
    val salesPagingFlow: Flow<PagingData<SaleWithClient>> = combine(
        dateFilter,
        salesUIState.map { it.selectedChipSales }.distinctUntilChanged()
    ) { dates, chip ->
        val fromDateLocalDateTime: LocalDateTime? = dates.first.takeIf { it.isNotBlank() }
            ?.let { DateUtils.parseSpanishDateToLocalDateTime(it) }
        val toDateLocalDateTime: LocalDateTime? = dates.second.takeIf { it.isNotBlank() }
            ?.let {
                DateUtils.parseSpanishDateToLocalDateTime(it)?.let { start ->
                    DateUtils.getEndOfDay(start)
                }
            }

        val isCredit = when (chip) {
            SelectedChipSales.ALL -> null
            SelectedChipSales.CASH -> false
            SelectedChipSales.CREDIT -> true
        }

        val (finalFromDate, finalToDate) = if (fromDateLocalDateTime != null && toDateLocalDateTime != null) {
            Pair(fromDateLocalDateTime, toDateLocalDateTime)
        } else {
            DateUtils.getTodayRange()
        }

        saleUseCase.getSalesPager(finalFromDate, finalToDate, isCredit).flow
    }.flatMapLatest { it }
    .cachedIn(viewModelScope)

    private val paginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _salesUIState.update { it.copy(isLoading = isLoading) }
        },
        onRequest = { nextOffset ->
            try {
                val dates = dateFilter.value
                val chip = salesUIState.value.selectedChipSales

                val fromDateLocalDateTime: LocalDateTime? = dates.first.takeIf { it.isNotBlank() }
                    ?.let { DateUtils.parseSpanishDateToLocalDateTime(it) }
                val toDateLocalDateTime: LocalDateTime? = dates.second.takeIf { it.isNotBlank() }
                    ?.let {
                        DateUtils.parseSpanishDateToLocalDateTime(it)?.let { start ->
                            DateUtils.getEndOfDay(start)
                        }
                    }

                val isCredit = when (chip) {
                    SelectedChipSales.ALL -> null
                    SelectedChipSales.CASH -> false
                    SelectedChipSales.CREDIT -> true
                }

                suspend {
                    if (fromDateLocalDateTime != null && toDateLocalDateTime != null) {
                        saleUseCase.getSalesManualPaged(
                            fromDate = fromDateLocalDateTime,
                            toDate = toDateLocalDateTime,
                            isCredit = isCredit,
                            limit = 20,
                            offset = nextOffset
                        )
                    } else {
                        val (startOfDay, endOfDay) = DateUtils.getTodayRange()
                        saleUseCase.getSalesManualPaged(
                            fromDate = startOfDay,
                            toDate = endOfDay,
                            isCredit = isCredit,
                            limit = 20,
                            offset = nextOffset
                        )
                    }
                }.let { 
                    Result.success(it.invoke())
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { items ->
            _salesUIState.value.items.size + items.size
        },
        onError = { error ->
            _salesUIState.update { it.copy(error = error?.message ?: "Unknown error") }
        },
        onSuccess = { items, _ ->
            _salesUIState.update {
                it.copy(
                    items = it.items + items,
                    endReached = items.size < 20,
                    error = null
                )
            }
        }
    )

    fun loadNextItems() {
        viewModelScope.launch {
            paginator.loadNextItems()
        }
    }


    private fun resetPagination() {
        _salesUIState.update {
            it.copy(
                items = emptyList(),
                endReached = false,
                error = null
            )
        }
        paginator.reset()
        loadNextItems()
    }

    fun resetForNewSale() {
        _salesUIState.update {
            it.copy(
                isUpdate = false,
                isClick = false,
                activeSaleId = null,
                idClient = null,
                salesType = SalesType.CASH,
                cartItems = emptyList(),
                salesField = SalesField(),
                cartItemsError = null,
                validationErrorDialog = null,
                originalDetails = emptyList()
            )
        }
    }


    val filteredDebts: StateFlow<List<DebtorEntity>> = combine(
        flow = allDebts,
        flow2 = salesUIState.map { unit -> unit.salesField.searchClientClick.value }
    ) { debts, q ->
        val query = q?.trim() ?: ""
        if (query.isEmpty()) {
            debts
        } else {
            debts.filter { debtor ->
                val fullName = listOf(debtor.firstName, debtor.lastName)
                    .joinToString(" ")
                fullName.contains(query, ignoreCase = true)
            }
        }

    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )


    val filteredCount: StateFlow<Int> = _salesUIState.map { it.cartItems.size }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = 0
        )
    val filteredProducts: StateFlow<List<ProductWithUnits>> = combine(
        flow = allProducts,
        flow2 = salesUIState.map { it.salesField.searchProductClick }) { products, searchField ->
        val query = searchField.value?.trim().orEmpty()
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
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            // Reaccionamos a cambios en filtros reiniciando la paginación manual para iOS
            combine(
                dateFilter,
                salesUIState.map { it.selectedChipSales }.distinctUntilChanged()
            ) { _, _ -> }.collect {
                resetPagination()
            }
        }
    }


    fun onValueSaleChanged(field: SaleField, value: Any) {


        when (field) {
            SaleField.CHIP -> {
                if (value is SelectedChipSales) {
                    _salesUIState.update { state ->
                        state.copy(selectedChipSales = value)
                    }
                }
            }

            SaleField.INCREASE -> {
                _salesUIState.update { state ->
                    if (state.salesField.typeOfUnit.value == TypeOfUnit.BOX) return@update state

                    val currentAmount = state.salesField.amount.value ?: 0
                    val newAmount = currentAmount + (value as? Int ?: 1)

                    val calculate = when (state.salesField.typeOfUnit.value) {
                        TypeOfUnit.UNIT -> (state.salesField.priceForUnits.value ?: 0.0) * newAmount
                        TypeOfUnit.BOX -> (state.salesField.priceForBox.value ?: 0.0) * newAmount
                        TypeOfUnit.IDL, null -> null
                    }


                    state.copy(
                        salesField = state.salesField.copy(
                            amount = state.salesField.amount.copy(value = newAmount, error = null),
                            subtotal = state.salesField.subtotal.copy(value = calculate)
                        ),
                    )
                }
            }


            SaleField.DECREASE -> {
                _salesUIState.update { state ->
                    if (state.salesField.typeOfUnit.value == TypeOfUnit.BOX) return@update state

                    val currentAmount = state.salesField.amount.value ?: 1
                    val decrement = value as? Int ?: 1
                    val newAmount = (currentAmount - decrement).coerceAtLeast(0)

                    val newSubtotal = when (state.salesField.typeOfUnit.value) {
                        TypeOfUnit.UNIT -> (state.salesField.priceForUnits.value ?: 0.0) * newAmount
                        TypeOfUnit.BOX -> (state.salesField.priceForBox.value ?: 0.0) * newAmount
                        TypeOfUnit.IDL -> null
                        null -> null
                    }

                    state.copy(
                        salesField = state.salesField.copy(
                            amount = state.salesField.amount.copy(value = newAmount, error = null),
                            subtotal = state.salesField.subtotal.copy(value = newSubtotal)
                        ),
                    )
                }
            }


            SaleField.TYPE_UNIT -> {
                if (value is TypeOfUnit) {
                    _salesUIState.update { state ->

                        val amount = if (value == TypeOfUnit.BOX) 1 else 0

                        val newSubtotal = if (amount > 0) {
                            when (value) {
                                TypeOfUnit.UNIT -> (state.salesField.priceForUnits.value
                                    ?: 0.0) * amount

                                TypeOfUnit.BOX -> (state.salesField.priceForBox.value
                                    ?: 0.0) * amount

                                TypeOfUnit.IDL -> 0.0
                            }
                        } else 0.0


                        state.copy(
                            salesField = state.salesField.copy(
                                amount = state.salesField.amount.copy(value = amount, error = null),
                                typeOfUnit = ValidateField(value = value),
                                subtotal = state.salesField.subtotal.copy(value = newSubtotal)
                            ),
                        )
                    }
                }
            }

            SaleField.BASE_OF_DEBT -> {
                if (value is Boolean) {
                    _salesUIState.update { state ->
                        val check = state.salesField.isBaseOfDeb.value
                        state.copy(
                            salesField = state.salesField.copy(
                                isBaseOfDeb = ValidateField(
                                    value = !check!!
                                )
                            )
                        )
                    }
                }
            }
        }
    }


    fun onFieldSearchChange(name: String, isClick: Boolean = false, idProductInput: Long? = null) {
        viewModelScope.launch {
            var idProduct: Long? = idProductInput
            var unitPrice: Double? = null
            var unitBox: Double? = null
            var stockAvailable: Int? = null
            var unitsPerBox: Int? = null

            if (isClick) {
                if (idProduct == null) {
                    val searchName = name.trim()
                    val nameSub = searchName.substringBeforeLast(" ").trim().lowercase()
                    val measureSub = searchName.substringAfterLast(" ").trim().lowercase()

                    idProduct = saleUseCase.getIdProductById(name = nameSub, measure = measureSub)
                }

                stockAvailable = saleUseCase.getStockById(idProduct) ?: 0

                idProduct?.let { id ->
                    inventoryUseCase.getProductById(idProduct = id)?.let { productWithUnits ->

                        unitPrice = productWithUnits.units.find { u -> u.unitType == "Unidad" }?.sellingPrice
                        unitBox = productWithUnits.units.find { u -> u.unitType == "Cajilla" }?.sellingPrice
                        unitsPerBox = productWithUnits.units.find { u -> u.unitType == "Cajilla" }?.quantityUnits ?: 1

                        val quantityInCart = _salesUIState.value.cartItems
                            .filter { it.idProduct.value == id }
                            .sumOf { item ->
                                val amount = item.amount.value ?: 0

                                val factor = if (item.typeOfUnit.value == TypeOfUnit.BOX) unitsPerBox else 1
                                amount * factor
                            }

                        stockAvailable = (stockAvailable ?: 0) - quantityInCart


                    }
                }
            }

            _salesUIState.update { salesUIState ->
                salesUIState.copy(
                    cartItemsError = null,
                    salesField = salesUIState.salesField.copy(
                        stockAvailable = ValidateField(
                            value = stockAvailable,
                            error = null
                        ),
                        idProduct = ValidateField(value = idProduct),
                        searchProductClick = salesUIState.salesField.searchProductClick.copy(
                            value = name,
                            error = null
                        ),
                        priceForUnits = salesUIState.salesField.priceForUnits.copy(
                            value = unitPrice,
                            error = null
                        ),
                        priceForBox = salesUIState.salesField.priceForBox.copy(
                            value = unitBox,
                            error = null
                        ),
                        unitsPerBox = unitsPerBox
                    ),
                )
            }
        }
    }


    fun selectSalesType(salesType: SalesType) {
        _salesUIState.update { salesUIState ->
            salesUIState.copy(salesType = salesType)
        }
    }

    fun addSaleToList() {
        viewModelScope.launch {
            val currentState = salesUIState.value


            val productName = currentState.salesField.searchProductClick.value
            val typeOfUnit = currentState.salesField.typeOfUnit.value
            val amount = currentState.salesField.amount.value
            val subtotal = currentState.salesField.subtotal.value
            val priceForUnits = currentState.salesField.priceForUnits.value
            val priceForBox = currentState.salesField.priceForBox.value
            val idProduct = currentState.salesField.idProduct.value
            val stockAvailable = currentState.salesField.stockAvailable.value

            val productNameError =
                if (productName.isNullOrEmpty()) "No has seleccionado un producto" else null
            val amountError = if (amount == null) "La cantidad debe de ser mayor a cero." else null
            val typeOfUnitError =
                if (typeOfUnit == TypeOfUnit.IDL) "Selecciona un tipo de unidad" else null
            val stockAvailableError = when {
                stockAvailable == null || stockAvailable <= 0 ->
                    "No hay unidades disponibles para vender"

                else -> {
                    val unitsPerBox = currentState.salesField.unitsPerBox ?: 1
                    val requiredUnits = if (typeOfUnit == TypeOfUnit.BOX) {
                        (amount ?: 0) * unitsPerBox
                    } else {
                        amount ?: 0
                    }

                    if (requiredUnits > stockAvailable) {
                        "No hay suficiente stock para vender"
                    } else {
                        null
                    }
                }
            }


            val hasError = listOfNotNull(
                productNameError,
                amountError,
                typeOfUnitError,
                stockAvailableError
            ).isNotEmpty()

            if (hasError) {
                _salesUIState.update { salesUIState ->
                    salesUIState.copy(
                        salesField = salesUIState.salesField.copy(
                            stockAvailable = ValidateField(
                                value = stockAvailable,
                                error = stockAvailableError
                            ),
                            searchProductClick = ValidateField(
                                value = productName ?: "",
                                error = productNameError
                            ),
                            amount = ValidateField(
                                value = amount,
                                error = amountError
                            ),
                            typeOfUnit = ValidateField(
                                value = typeOfUnit,
                                error = typeOfUnitError
                            )
                        ),
                    )
                }
                return@launch
            }


            val saleItem = SalesField(
                idProduct = ValidateField(value = idProduct),
                searchProductClick = ValidateField(value = productName),
                priceForUnits = ValidateField(value = priceForUnits),
                priceForBox = ValidateField(value = priceForBox),
                typeOfUnit = ValidateField(value = typeOfUnit),
                amount = ValidateField(value = amount),
                subtotal = ValidateField(value = subtotal)
            )
            addCartItem(saleItem)
            recalculateTotal()
            setFieldEmpty()

        }
    }

    private fun addCartItem(saleItem: SalesField) {
        _salesUIState.update { salesUIState ->
            val newList = salesUIState.cartItems.toMutableList().apply { add(saleItem) }
            salesUIState.copy(cartItems = newList)
        }
    }


    fun saveSale(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = salesUIState.value


            val cartItems = currentState.cartItems
            val salesType = currentState.salesType
            val isBaseOfDeb = currentState.salesField.isBaseOfDeb.value
            val searchClient = currentState.salesField.searchClientClick.value
            val total = currentState.salesField.total.value
            val saleDate = DateUtils.now()
            val isCredit = salesType == SalesType.CREDIT
            val idDebtor = currentState.idClient
            val isPaid = salesType == SalesType.CASH

            val cartItemsError =
                if (cartItems.isEmpty()) "No has agregado nada al carrito!" else null
            val searchClientError =
                if (salesType == SalesType.CREDIT && searchClient.isNullOrEmpty())
                    "Debes de buscar un cliente" else null

            if (listOf(cartItemsError, searchClientError).any { it != null }) {
                _salesUIState.update { ui ->
                    ui.copy(
                        cartItemsError = cartItemsError,
                        salesField = ui.salesField.copy(
                            searchClientClick = ValidateField(
                                value = searchClient,
                                error = searchClientError
                            )
                        )
                    )
                }
                return@launch
            }

            // Stock Validation for Update
            if (currentState.isUpdate) {
                val validationErrors = mutableListOf<String>()

                cartItems.forEach { item ->
                    val idProduct = item.idProduct.value!!
                    val productName = item.searchProductClick.value ?: "Unknown"
                    val newQuantity = item.amount.value ?: 0
                    val targetUnitType = item.typeOfUnit.value ?: TypeOfUnit.UNIT

                    // Get current stock from DB
                    val product = inventoryUseCase.getProductById(idProduct)
                    val currentStock = saleUseCase.getStockById(idProduct) ?: 0

                    // Get original quantity of this product in this sale
                    val originalLines = currentState.originalDetails.filter { it.detail.idProduct == idProduct }

                    val unitsPerBox = product?.units?.find { it.unitType == "Cajilla" }?.quantityUnits ?: 1

                    val originalStockRestorable = originalLines.sumOf { detail ->
                        val qty = detail.detail.quantity
                        if (detail.unitType == "Cajilla") qty * unitsPerBox else qty
                    }

                    val newStockRequired = if (targetUnitType == TypeOfUnit.BOX) {
                        newQuantity * unitsPerBox
                    } else {
                        newQuantity
                    }

                    val maxAvailable = currentStock + originalStockRestorable

                    if (newStockRequired > maxAvailable) {
                        validationErrors.add("- $productName: Pides $newStockRequired unidades, disponible $maxAvailable.")
                    }
                }

                if (validationErrors.isNotEmpty()) {
                    val message = "No se puede actualizar la venta por falta de stock:\n" + validationErrors.joinToString("\n")
                    _salesUIState.update { it.copy(validationErrorDialog = message) }
                    return@launch
                }
            }

            try {
                val finalSaleDate = if (currentState.activeSaleId != null) {
                    DateUtils.now()
                } else {
                    DateUtils.now()
                }

                val saleModel = SaleModel(
                    id = currentState.activeSaleId ?: 0,
                    totalSale = total!!,
                    saleDate = finalSaleDate,
                    isCredit = isCredit,
                    isPaid = isPaid,
                    idDebtor = idDebtor
                )

                val salesDetails = cartItems.map { item ->
                    val idProduct = item.idProduct.value!!
                    val unitsForProduct = salesDetailUseCase.getUnitsByProduct(idProduct)
                    
                    val targetUnitType = item.typeOfUnit.value?.toSaleString()
                    val unitEntity = unitsForProduct.firstOrNull { it.unitType == targetUnitType }
                        ?: unitsForProduct.first()

                    SalesDetailModel(
                        id = 0,
                        idSale = currentState.activeSaleId ?: 0,
                        idProduct = idProduct,
                        idUnit = unitEntity.idUnit,
                        quantity = item.amount.value ?: 0,
                        unitPrice = item.priceForUnits.value ?: item.priceForBox.value ?: 0.0,
                        total = item.subtotal.value ?: 0.0
                    )
                }

                if (currentState.activeSaleId != null) {
                    saleUseCase.updateSale(
                         saleModel = saleModel,
                         detailModels = salesDetails,
                         createBaseDebt = isBaseOfDeb == true
                    )
                } else {
                    saleUseCase.confirmSale(
                        saleModel = saleModel,
                        detailModels = salesDetails,
                        createBaseDebt = isBaseOfDeb == true
                    )
                }
                
                showTemporarySuccess()
                resetPagination()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun showTemporarySuccess(durationMillis: Long = 2000) {
        viewModelScope.launch {
            _salesUIState.update { state ->
                state.copy(isActionSuccessful = true)
            }
            delay(timeMillis = durationMillis)
            _salesUIState.update { state ->
                state.copy(isActionSuccessful = false)
            }
        }
    }

    fun prepareEdit(saleId: Long) {
        viewModelScope.launch {
            combine(
                saleUseCase.getSaleWithClientById(saleId),
                saleUseCase.getSaleDetailsWithProduct(saleId)
            ) { saleClient, details ->
                 Pair(saleClient, details)
            }.collect { (saleClient, details) ->
                if (saleClient == null) return@collect

                val sale = saleClient.sale
                val clientName = if (saleClient.clientFirstName != null) "${saleClient.clientFirstName} ${saleClient.clientLastName}" else ""
                
                val mappedCartItems = details.map { item ->
                    val typeOfUnit = if (item.unitType == "Cajilla") TypeOfUnit.BOX else TypeOfUnit.UNIT

                    val productInfo = inventoryUseCase.getProductById(item.detail.idProduct)
                    val priceUnit = productInfo?.units?.find { it.unitType == "Unidad" }?.sellingPrice
                    val priceBox = productInfo?.units?.find { it.unitType == "Cajilla" }?.sellingPrice
                    
                    SalesField(
                        idProduct = ValidateField(value = item.detail.idProduct),
                        searchProductClick = ValidateField(value = item.productName),
                        amount = ValidateField(value = item.detail.quantity),
                        typeOfUnit = ValidateField(value = typeOfUnit),
                        subtotal = ValidateField(value = item.detail.total),
                        priceForUnits = ValidateField(value = priceUnit),
                        priceForBox = ValidateField(value = priceBox),
                        stockAvailable = ValidateField(value = 999), // Placeholder, strictly we should calc stock + current quantity
                        unitsPerBox = productInfo?.units?.find { it.unitType == "Cajilla" }?.quantityUnits
                    )
                }

                _salesUIState.update { current ->
                    current.copy(
                        isUpdate = true,
                        isClick = true,
                        activeSaleId = saleId,
                        idClient = sale.idDebtor,
                        salesType = if (sale.isCredit) SalesType.CREDIT else SalesType.CASH,
                        cartItems = mappedCartItems,
                        salesField = current.salesField.copy(
                            searchClientClick = ValidateField(value = clientName),
                            total = ValidateField(value = sale.totalSale)
                        )
                    )
                }
                 throw kotlinx.coroutines.CancellationException("Loaded")
            }
        }
    }


    fun recalculateTotal() {
        val total = _salesUIState.value.cartItems
            .mapNotNull { it.subtotal.value }
            .sum()

        _salesUIState.update { salesUIState ->
            salesUIState.copy(
                salesField = salesUIState.salesField.copy(
                    total = ValidateField(value = total)
                ),
            )
        }
    }

    fun setFieldEmpty() {
        _salesUIState.update { salesUIState ->
            salesUIState.copy(
                salesField = salesUIState.salesField.copy(
                    stockAvailable = ValidateField(
                        value = null,
                        error = null
                    ),
                    idProduct = ValidateField(
                        value = null,
                        error = null
                    ),
                    searchProductClick = ValidateField(
                        value = "",
                        error = null
                    ),
                    priceForUnits = ValidateField(
                        value = null,
                        error = "esperando..."
                    ),
                    priceForBox = ValidateField(
                        value = null,
                        error = "esperando..."
                    ),
                    typeOfUnit = ValidateField(
                        value = TypeOfUnit.IDL,
                        error = null
                    ),
                    amount = ValidateField(
                        value = 0,
                        error = null
                    ),
                    subtotal = ValidateField(
                        value = 0.0,
                        error = null
                    )
                ),
            )
        }

    }

    fun removeAt(index: Int) {
        _salesUIState.update { currentState ->
            val currentList = currentState.cartItems.toMutableList()

            if (index in currentList.indices) {
                currentList.removeAt(index)
            }


            val newTotal = currentList.sumOf { item ->
                val amount = item.amount.value ?: 0
                val price = if (item.typeOfUnit.value == TypeOfUnit.UNIT)
                    item.priceForUnits.value ?: 0.0
                else
                    item.priceForBox.value ?: 0.0
                amount * price
            }

            currentState.copy(
                cartItems = currentList,
                salesField = currentState.salesField.copy(
                    total = ValidateField(value = newTotal, error = null),

                )
            )
        }
    }

    fun showDeleteDialog(show: Boolean) {
        _salesUIState.update { it.copy(showDeleteDialog = show) }
    }

    fun deleteSale(saleId: Long, onSuccess: () -> Unit) {
        viewModelScope.launch {
            try {
                saleUseCase.deleteSaleWithInventoryUpdate(saleId)
                resetPagination()
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun increaseCartItem(index: Int) {
        _salesUIState.update { currentState ->
            val currentList = currentState.cartItems.toMutableList()
            if (index !in currentList.indices) return@update currentState

            val item = currentList[index]
            val currentAmount = item.amount.value ?: 0
            val newAmount = currentAmount + 1

            // Helper to calc subtotal
            val price = if (item.typeOfUnit.value == TypeOfUnit.UNIT)
                item.priceForUnits.value ?: 0.0
            else
                item.priceForBox.value ?: 0.0
            
            val newSubtotal = newAmount * price

            val newItem = item.copy(
                amount = item.amount.copy(value = newAmount),
                subtotal = item.subtotal.copy(value = newSubtotal)
            )
            currentList[index] = newItem

            val newTotal = currentList.sumOf { it.subtotal.value ?: 0.0 }

            currentState.copy(
                cartItems = currentList,
                salesField = currentState.salesField.copy(
                    total = ValidateField(value = newTotal)
                )
            )
        }
    }

    fun decreaseCartItem(index: Int) {
        _salesUIState.update { currentState ->
            val currentList = currentState.cartItems.toMutableList()
            if (index !in currentList.indices) return@update currentState

            val item = currentList[index]
            val currentAmount = item.amount.value ?: 0
            if (currentAmount <= 1) return@update currentState // Don't go below 1, use delete for that

            val newAmount = currentAmount - 1
            
            // Helper to calc subtotal
            val price = if (item.typeOfUnit.value == TypeOfUnit.UNIT)
                item.priceForUnits.value ?: 0.0
            else
                item.priceForBox.value ?: 0.0
            
            val newSubtotal = newAmount * price

            val newItem = item.copy(
                amount = item.amount.copy(value = newAmount),
                subtotal = item.subtotal.copy(value = newSubtotal)
            )
            currentList[index] = newItem

            val newTotal = currentList.sumOf { it.subtotal.value ?: 0.0 }

            currentState.copy(
                cartItems = currentList,
                salesField = currentState.salesField.copy(
                    total = ValidateField(value = newTotal)
                )
            )
        }
    }


    fun onFieldSearchClientChange(name: String, isClick: Boolean = false, idDebtor: Long? = null) {
        viewModelScope.launch {
            var idClient: Long? = null

            if (isClick && idDebtor != null) {
                idClient = idDebtor

            }
            _salesUIState.update { salesUIState ->
                salesUIState.copy(
                    isClick = isClick,
                    idClient = idClient,
                    salesField = salesUIState.salesField.copy(
                        searchClientClick = ValidateField(
                            value = name
                        )
                    )
                )
            }
        }

    }

    fun onClickChanged() {
        _salesUIState.update { salesUIState ->
            salesUIState.copy(
                isClick = false,
                salesField = salesUIState.salesField.copy(
                    searchClientClick = ValidateField(
                        value = ""
                    )
                )
            )
        }
    }

    fun onFieldValueFilterChange(newValue: String, fieldSale: FilterSaleField) {
        _salesUIState.update { currentState ->
            when (fieldSale) {
                FilterSaleField.NONE -> currentState
                FilterSaleField.FROM_DATE -> {
                    currentState.copy(
                        fromDate = newValue
                    )
                }

                FilterSaleField.TO_DATE -> {
                    currentState.copy(
                        toDate = newValue
                    )
                }
            }
        }
    }

    fun clearDateFilters() {
        _salesUIState.update { currentState ->
            currentState.copy(
                fromDate = "",
                toDate = ""
            )
        }
    }


    fun loadSaleDetails(saleId: Long) {
        viewModelScope.launch {
            val saleFlow = saleUseCase.getSaleWithClientById(saleId)
            val detailsFlow = saleUseCase.getSaleDetailsWithProduct(saleId)

            combine(saleFlow, detailsFlow) { sale, details ->
                Pair(sale, details)
            }.collect { (sale, details) ->
                _salesUIState.update { current ->
                    current.copy(
                        saleDetailData = current.saleDetailData.copy(
                            saleDetails = details,
                            saleDate = sale?.sale?.saleDate?.let { formatDateTimeToSpanish(it) } ?: "",
                            clientName = if (sale?.clientFirstName != null && sale.clientLastName != null) {
                                "${sale.clientFirstName} ${sale.clientLastName}"
                            } else {
                                "Público General"
                            },
                            saleTotal = sale?.sale?.totalSale ?: 0.0,
                            isCredit = sale?.sale?.isCredit ?: false
                        )
                    )
                }
            }
        }
    }

    private fun formatDateTimeToSpanish(dateTime:LocalDateTime): String {
        return DateUtils.formatDateTimeSpanish(dateTime)
    }
    fun dismissErrorDialog() {
        _salesUIState.update { it.copy(validationErrorDialog = null) }
    }
}