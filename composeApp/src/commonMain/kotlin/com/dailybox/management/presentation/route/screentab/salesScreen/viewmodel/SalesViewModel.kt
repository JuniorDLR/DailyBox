package com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.DebtorWithSales
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.baseOfDeb.BaseOfDebModel
import com.dailybox.management.domain.baseOfDeb.BaseOfDebUseCase
import com.dailybox.management.domain.inventory.model.InventoryMovementModel
import com.dailybox.management.domain.inventory.usecase.InventoryUseCase
import com.dailybox.management.domain.sale.SaleModel
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.domain.saleDetail.SaleDetailUseCase
import com.dailybox.management.domain.saleDetail.SalesDetailModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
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
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime


class SalesViewModel(
    private val saleUseCase: SaleUseCase,
    private val inventoryUseCase: InventoryUseCase,
    private val salesDetailUseCase: SaleDetailUseCase,
    private val baseOfDebUseCase: BaseOfDebUseCase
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

    private val allDebtAndSale: Flow<List<DebtorWithSales>> =
        dateFilter.flatMapLatest { (fromDate, toDate) ->
            val fromDateLocalDateTime = fromDate.takeIf { it.isNotBlank() }
                ?.let { parseSpanishDateToLocalDateTime(it, isEndOfDay = false) }
            val toDateLocalDateTime = toDate.takeIf { it.isNotBlank() }
                ?.let { parseSpanishDateToLocalDateTime(it, isEndOfDay = true) }

            if (fromDateLocalDateTime != null && toDateLocalDateTime != null) {
                saleUseCase.getDebtorsWithSalesAndDebtByDateRange(
                    fromDate = fromDateLocalDateTime,
                    toDate = toDateLocalDateTime
                )
            } else {
                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val startOfDay = LocalDateTime(
                    year = now.year,
                    monthNumber = now.monthNumber,
                    dayOfMonth = now.dayOfMonth,
                    hour = 0,
                    minute = 0,
                    second = 0,
                    nanosecond = 0
                )
                val endOfDay = LocalDateTime(
                    year = now.year,
                    monthNumber = now.monthNumber,
                    dayOfMonth = now.dayOfMonth,
                    hour = 23,
                    minute = 59,
                    second = 59,
                    nanosecond = 999_999_999
                )
                saleUseCase.getDebtorsWithSalesAndDebtByDateRange(
                    fromDate = startOfDay,
                    toDate = endOfDay
                )
            }
        }

    val filterSale: StateFlow<List<DebtorWithSales>> = combine(
        allDebtAndSale,
        salesUIState.map { it.selectedChipSales },
    ) { debtorsWithSales, chip ->
        debtorsWithSales.mapNotNull { debtorWithSales ->
            val filteredSales = when (chip) {
                SelectedChipSales.ALL -> debtorWithSales.sales
                SelectedChipSales.CASH -> debtorWithSales.sales.filter { !it.isCredit }
                SelectedChipSales.CREDIT -> debtorWithSales.sales.filter { it.isCredit }
            }
            if (filteredSales.isNotEmpty()) debtorWithSales.copy(sales = filteredSales)
            else null
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )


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
            collectUiState(flow = allDebtAndSale) { newState ->
                _salesUIState.update { current ->
                    current.copy(
                        uiState = newState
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
            val saleDate = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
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


            try {
                val saleModel = SaleModel(
                    id = 0,
                    totalSale = total!!,
                    saleDate = saleDate,
                    isCredit = isCredit,
                    isPaid = isPaid,
                    idDebtor = idDebtor
                )

                val idSale = saleUseCase.addSale(saleModel)
                val salesDetails = cartItems.map { item ->

                    val idProduct = item.idProduct.value!!
                    val unitsForProduct = salesDetailUseCase.getUnitsByProduct(idProduct)
                    val unitEntity =
                        unitsForProduct.first { it.unitType == item.typeOfUnit.value?.toSaleString() }

                    SalesDetailModel(
                        id = 0,
                        idSale = idSale,
                        idProduct = idProduct,
                        idUnit = unitEntity.idUnit,
                        quantity = item.amount.value ?: 0,
                        unitPrice = item.priceForUnits.value ?: item.priceForBox.value ?: 0.0,
                        total = item.subtotal.value ?: 0.0
                    )
                }

                cartItems.forEach { item ->
                    val idProduct = item.idProduct.value!!
                    val amountSold = item.amount.value ?: 0

                    val productWithUnits = inventoryUseCase.getProductById(idProduct)
                    val unitEntity =
                        productWithUnits?.units?.find { it.unitType == item.typeOfUnit.value?.toSaleString() }
                    val conversionFactor = unitEntity?.quantityUnits ?: 1
                    val quantityToDeduct = amountSold * conversionFactor

                    val stocks = inventoryUseCase.getStocksByProductId(idProduct)
                    val stockToUpdate = stocks.firstOrNull()

                    if (stockToUpdate != null) {
                        val currentQuantity = stockToUpdate.quantityUnitPerBox
                        val currentTotalPurchasePrice = stockToUpdate.totalPurchasePrice
                        
                        val newQuantity = currentQuantity - quantityToDeduct
                        val newTotalPurchasePrice = if (currentQuantity > 0) {
                             (currentTotalPurchasePrice * newQuantity) / currentQuantity
                        } else {
                            0.0
                        }

                        val updatedStock = stockToUpdate.copy(
                            quantityUnitPerBox = newQuantity,
                            totalPurchasePrice = newTotalPurchasePrice
                        )

                        val movement = InventoryMovementModel(
                            id = 0,
                            idProduct = idProduct,
                            idSale = idSale,
                            movementType = "SALIDA",
                            amount = quantityToDeduct,
                            movementDate = saleDate,
                            total = item.subtotal.value ?: 0.0,
                            description = "Venta #$idSale"
                        )

                        inventoryUseCase.updateStockAndInsertInventoryMovement(
                            updatedStock,
                            movement
                        )
                    }
                }

                if (isBaseOfDeb == true) {
                    val debtDate =
                        Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                    cartItems.forEach { item ->
                        baseOfDebUseCase.addBaseOfDebt(
                            baseOfDebModel = BaseOfDebModel(
                                id = 0,
                                idDebtor = idDebtor!!,
                                idProduct = item.idProduct.value!!,
                                amount = item.amount.value!!,
                                debtDate = debtDate,
                                isPending = true
                            )
                        )
                    }
                }
                salesDetailUseCase.addSalesDetail(salesDetails)
                onSuccess()
            } catch (e: Exception) {
                e.printStackTrace()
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

    private fun parseSpanishDateToLocalDateTime(
        dateString: String,
        isEndOfDay: Boolean = false
    ): LocalDateTime? {
        return try {
            val parts = dateString.split("/")
            if (parts.size == 3) {
                val day = parts[0].toInt()
                val month = parts[1].toInt()
                val year = parts[2].toInt()

                if (isEndOfDay) {
                    LocalDateTime(
                        year = year,
                        monthNumber = month,
                        dayOfMonth = day,
                        hour = 23,
                        minute = 59,
                        second = 59,
                        nanosecond = 999_999_999
                    )
                } else {
                    LocalDateTime(
                        year = year,
                        monthNumber = month,
                        dayOfMonth = day,
                        hour = 0,
                        minute = 0,
                        second = 0,
                        nanosecond = 0
                    )
                }
            } else {
                null
            }
        } catch (e: Exception) {
            null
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
        val day = dateTime.dayOfMonth.toString().padStart(2, '0')
        val month = dateTime.monthNumber.toString().padStart(2, '0')
        val year = dateTime.year
        val hour = if (dateTime.hour > 12) dateTime.hour - 12 else if (dateTime.hour == 0) 12 else dateTime.hour
        val minute = dateTime.minute.toString().padStart(2, '0')
        val amPm = if (dateTime.hour >= 12) "PM" else "AM"
        
        return "$day/$month/$year $hour:$minute $amPm"
    }
}