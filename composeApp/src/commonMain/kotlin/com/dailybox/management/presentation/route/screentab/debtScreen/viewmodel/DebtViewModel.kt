package com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.debt.DebtUseCase
import com.dailybox.management.domain.debt.model.DebtModel
import com.dailybox.management.domain.debt.model.DebtUI
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.model.DetailDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtCounts
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtItem
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtUIState
import com.dailybox.management.presentation.route.screentab.debtScreen.model.PaginatedDebtItems
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtsField
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtsField.*
import com.dailybox.management.presentation.route.screentab.debtScreen.model.HandledButtonDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.model.SelectedChipDebt
import com.dailybox.management.util.DateUtils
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.CoroutineScope
import com.dailybox.management.util.DefaultPaginator
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import com.dailybox.management.domain.sale.SaleUseCase
import androidx.paging.PagingData
import androidx.paging.cachedIn
import androidx.paging.map
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import com.dailybox.management.domain.debt.model.DebtDetailModel
import com.dailybox.management.presentation.route.screentab.debtScreen.model.ContainerDebtUI


class DebtViewModel(
    private val debtUseCase: DebtUseCase,
    private val saleUseCase: SaleUseCase
) : ViewModel() {

    private val _debtUIState = MutableStateFlow(DebtUIState())
    val debtUIState: StateFlow<DebtUIState> = _debtUIState

    private var detailJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val debtorPagingFlow = combine(
        debtUIState.map { it.searchName }.distinctUntilChanged(),
        debtUIState.map { it.selectedChipDebt }.distinctUntilChanged(),
        debtUIState.map { it.sortByRecency }.distinctUntilChanged()
    ) { query, chip, sortByRecency ->
        Triple(query, chip, sortByRecency)
    }.flatMapLatest { (query, chip, sortByRecency) ->
        debtUseCase.getDebtorsPagingFlow(
            query = query.takeIf { it.isNotBlank() },
            sortByRecency = sortByRecency,
            chipFilter = chip.name
        ).cachedIn(viewModelScope)
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    val unpaidSalesPagingFlow = debtUIState.map { it.debtDetail.debtorId }
        .distinctUntilChanged()
        .flatMapLatest { debtorId ->
            if (debtorId == null) flowOf(PagingData.empty())
            else saleUseCase.getUnpaidCreditSalesPager(debtorId).flow
                .map { pagingData ->
                    pagingData.map { detail ->
                        val dateMillis = detail.saleDate ?: 0L
                        val dateStr = DateUtils.formatDateTimeMillis(dateMillis)
                        DebtItem(
                            detailId = detail.detailId ?: 0L,
                            saleId = detail.idSale ?: 0L,
                            product = "${detail.productName} ${detail.productMeasure}",
                            quantity = detail.quantity ?: 0,
                            date = dateStr,
                            total = detail.total ?: 0.0
                        )
                    }
                }.cachedIn(viewModelScope)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val paidSalesPagingFlow = debtUIState.map { it.debtDetail.debtorId }
        .distinctUntilChanged()
        .flatMapLatest { debtorId ->
            if (debtorId == null) flowOf(PagingData.empty())
            else saleUseCase.getPaidCreditSalesPager(debtorId).flow
                .map { pagingData ->
                    pagingData.map { detail ->
                        val dateMillis = detail.saleDate ?: 0L
                        val dateStr = DateUtils.formatDateTimeMillis(dateMillis)
                        DebtItem(
                            detailId = detail.detailId ?: 0L,
                            saleId = detail.idSale ?: 0L,
                            product = "${detail.productName} ${detail.productMeasure}",
                            quantity = detail.quantity ?: 0,
                            date = dateStr,
                            total = detail.total ?: 0.0
                        )
                    }
                }.cachedIn(viewModelScope)
        }


    private val debtorPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _debtUIState.update { it.copy(debtorList = it.debtorList.copy(isLoading = isLoading)) }
        },
        onRequest = { nextOffset ->
            try {
                val query = debtUIState.value.searchName.takeIf { it.isNotBlank() }
                val sortByRecency = debtUIState.value.sortByRecency
                val chipFilter = debtUIState.value.selectedChipDebt.name
                Result.success(debtUseCase.getDebtorsManualPaged(20, nextOffset, query, sortByRecency, chipFilter))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { debtorList: List<DebtUI> ->
            debtUIState.value.debtorList.items.size + debtorList.size
        },
        onError = { throwable: Throwable? ->
            _debtUIState.update { state: DebtUIState ->
                state.copy(debtorList = state.debtorList.copy(error = throwable?.message))
            }
        },
        onSuccess = { newDebtors: List<DebtUI>, nextKey: Int ->
            _debtUIState.update { state: DebtUIState ->
                val currentItems = state.debtorList.items
                state.copy(
                    debtorList = state.debtorList.copy(
                        items = currentItems + newDebtors,
                        endReached = newDebtors.size < 20,
                        uiState = if (currentItems.isEmpty() && newDebtors.isEmpty()) UiState.EMPTY else UiState.SUCCESS
                    )
                )
            }
        }
    )

    init {
        loadNextDebtors()
    }

    fun loadNextDebtors() {
        val listState = debtUIState.value.debtorList
        if (listState.isLoading || listState.endReached) return
        viewModelScope.launch { debtorPaginator.loadNextItems() }
    }

    private fun resetDebtorPagination() {
        _debtUIState.update { it.copy(debtorList = it.debtorList.copy(items = emptyList(), endReached = false)) }
        debtorPaginator.reset()
        loadNextDebtors()
    }

    private val unpaidSalesPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(unpaidSales = it.debtDetail.unpaidSales.copy(isLoading = isLoading))) }
        },
        onRequest = { nextOffset ->
            try {
                val debtorId = debtUIState.value.debtDetail.debtorId ?: return@DefaultPaginator Result.failure(Exception("No debtor ID"))
                Result.success(saleUseCase.getUnpaidCreditSalesPaged(debtorId, 20, nextOffset))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { salesList: List<DebtDetailModel> ->
            debtUIState.value.debtDetail.unpaidSales.items.size + salesList.size
        },
        onError = { throwable: Throwable? ->
            _debtUIState.update { state: DebtUIState ->
                state.copy(debtDetail = state.debtDetail.copy(unpaidSales = state.debtDetail.unpaidSales.copy(isLoading = false)))
            }
        },
        onSuccess = { newSales: List<DebtDetailModel>, nextKey: Int ->
            _debtUIState.update { state: DebtUIState ->
                val currentItems = state.debtDetail.unpaidSales.items
                val newItems = newSales.map { detail ->
                    val dateMillis = detail.saleDate ?: 0L
                    val dateStr = DateUtils.formatDateTimeMillis(dateMillis)
                    DebtItem(
                        detailId = detail.detailId ?: 0L,
                        saleId = detail.idSale ?: 0L,
                        product = "${detail.productName} ${detail.productMeasure}",
                        quantity = detail.quantity ?: 0,
                        date = dateStr,
                        total = detail.total ?: 0.0
                    )
                }
                state.copy(
                    debtDetail = state.debtDetail.copy(
                        unpaidSales = state.debtDetail.unpaidSales.copy(
                            items = currentItems + newItems,
                            endReached = newSales.size < 20
                        )
                    )
                )
            }
        }
    )

    private val paidSalesPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(paidSales = it.debtDetail.paidSales.copy(isLoading = isLoading))) }
        },
        onRequest = { nextOffset ->
            try {
                val debtorId = debtUIState.value.debtDetail.debtorId ?: return@DefaultPaginator Result.failure(Exception("No debtor ID"))
                Result.success(saleUseCase.getPaidCreditSalesPaged(debtorId, 20, nextOffset))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { salesList: List<DebtDetailModel> ->
            debtUIState.value.debtDetail.paidSales.items.size + salesList.size
        },
        onError = { throwable: Throwable? ->
            _debtUIState.update { state: DebtUIState ->
                state.copy(debtDetail = state.debtDetail.copy(paidSales = state.debtDetail.paidSales.copy(isLoading = false)))
            }
        },
        onSuccess = { newSales: List<DebtDetailModel>, nextKey: Int ->
            _debtUIState.update { state: DebtUIState ->
                val currentItems = state.debtDetail.paidSales.items
                val newItems = newSales.map { detail ->
                    val dateMillis = detail.saleDate ?: 0L
                    val dateStr = DateUtils.formatDateTimeMillis(dateMillis)
                    DebtItem(
                        detailId = detail.detailId ?: 0L,
                        saleId = detail.idSale ?: 0L,
                        product = "${detail.productName} ${detail.productMeasure}",
                        quantity = detail.quantity ?: 0,
                        date = dateStr,
                        total = detail.total ?: 0.0
                    )
                }
                state.copy(
                    debtDetail = state.debtDetail.copy(
                        paidSales = state.debtDetail.paidSales.copy(
                            items = currentItems + newItems,
                            endReached = newSales.size < 20
                        )
                    )
                )
            }
        }
    )

    fun loadNextUnpaidSales(scope: CoroutineScope = viewModelScope) {
        val unpaidState = debtUIState.value.debtDetail.unpaidSales
        if (unpaidState.isLoading || unpaidState.endReached) return
        scope.launch { unpaidSalesPaginator.loadNextItems() }
    }

    fun loadNextPaidSales(scope: CoroutineScope = viewModelScope) {
        val paidState = debtUIState.value.debtDetail.paidSales
        if (paidState.isLoading || paidState.endReached) return
        scope.launch { paidSalesPaginator.loadNextItems() }
    }

    private fun resetUnpaidSalesPagination(scope: CoroutineScope = viewModelScope) {
        _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(unpaidSales = PaginatedDebtItems())) }
        unpaidSalesPaginator.reset()
        loadNextUnpaidSales(scope)
    }

    private fun resetPaidSalesPagination(scope: CoroutineScope = viewModelScope) {
        _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(paidSales = PaginatedDebtItems())) }
        paidSalesPaginator.reset()
        loadNextPaidSales(scope)
    }

    private val allDebt: Flow<List<DebtUI>> = debtUseCase.getDebtorsByRecency()
    private fun setProcessState(state: ProcessState) {
        _debtUIState.update { it.copy(processState = state) }
    }


    private fun clearDebtFields() {
        _debtUIState.update {
            it.copy(
                debtsFields = it.debtsFields.copy(
                    idDebt = null,
                    fullName = "",
                    firstName = "",
                    lastName = "",
                    firstNameError = null,
                    lastNameError = null
                )
            )
        }
    }

    fun enableUpdate(isUpdate: Boolean) {
        _debtUIState.update {
            it.copy(
                isUpdate = isUpdate
            )
        }
    }

    fun restoreToField(idDebt: DetailDebt?) {
        detailJob?.cancel()
        
        if (idDebt == null) {
            clearDetailState()
            return
        }

        // Clear previous state before loading new data
        clearDetailState()

        // Set debtorId immediately so paginators launcher later in detailJob have it
        _debtUIState.update { 
            it.copy(
                debtsFields = it.debtsFields.copy(idDebt = idDebt.idDebt),
                debtDetail = it.debtDetail.copy(debtorId = idDebt.idDebt)
            )
        }

        detailJob = viewModelScope.launch {
            // Update debtorId and basic info
            launch {
                debtUseCase.getDebtorsWithSales(idDebtor = idDebt.idDebt)
                    .collect { listaDeDeudores ->
                        if (listaDeDeudores.isNotEmpty()) {
                            val debt = listaDeDeudores.first()
                            val activeSales = debt.sales.filter { !it.isPaid && it.isCredit }
                            val totalAmount = activeSales.sumOf { it.totalSale }
                            val activeCount = activeSales.size
                            
                            _debtUIState.update {
                                it.copy(
                                    debtsFields = it.debtsFields.copy(
                                        idDebt = debt.debtor.id,
                                        fullName = "${debt.debtor.firstName} ${debt.debtor.lastName}",
                                        firstName = debt.debtor.firstName,
                                        lastName = debt.debtor.lastName
                                    ),
                                    debtDetail = it.debtDetail.copy(
                                        debtorId = debt.debtor.id,
                                        totalDebt = totalAmount,
                                        activeDebtCount = activeCount
                                    )
                                )
                            }
                        }
                    }
            }

            // Sync manual pagination (iOS)
            resetUnpaidSalesPagination(this)
            resetPaidSalesPagination(this)

            // Load containers
            launch {
                debtUseCase.getPendingContainerDebts(debtorId = idDebt.idDebt).collect { containers ->
                    val containerItems = containers.map { item ->
                        val dateStr = "${DateUtils.formatDateDDMMYYYY(item.debtDate)} ${DateUtils.formatTime12Hour(item.debtDate.hour, item.debtDate.minute)}"
                        ContainerDebtUI(
                            id = item.id,
                            productName = "${item.productName} ${item.productMeasure}",
                            quantity = item.amount,
                            date = dateStr
                        )
                    }
                    _debtUIState.update {
                        it.copy(debtDetail = it.debtDetail.copy(containerDebts = containerItems))
                    }
                }
            }
        }
    }

    private fun clearDetailState() {
        _debtUIState.update {
            it.copy(
                debtsFields = it.debtsFields.copy(
                    idDebt = null,
                    fullName = "",
                    firstName = "",
                    lastName = ""
                ),
                debtDetail = it.debtDetail.copy(
                    debtorId = null,
                    unpaidSales = it.debtDetail.unpaidSales.copy(items = emptyList(), endReached = false, isLoading = false),
                    paidSales = it.debtDetail.paidSales.copy(items = emptyList(), endReached = false, isLoading = false),
                    containerDebts = emptyList(),
                    totalDebt = 0.0,
                    activeDebtCount = 0
                )
            )
        }
    }


    val filterDebt: StateFlow<List<DebtUI>> = combine(
        flow = allDebt,
        flow2 = debtUIState.map { it.selectedChipDebt },
        flow3 = debtUIState.map { it.searchName }
    ) { debts, selectedChip, query ->

        val filteredByQuery = if (query.isNotBlank()) {
            debts.filter {
                it.firstName.contains(other = query, ignoreCase = true) || it.lastName.contains(
                    other = query,
                    ignoreCase = true
                )
            }
        } else {
            debts
        }

        val filteredByChip = when (selectedChip) {
            SelectedChipDebt.ACTIVE -> filteredByQuery.filter { it.activeDebts > 0 }
            SelectedChipDebt.WITHOUT_DEBT -> filteredByQuery.filter { it.activeDebts == 0 }
            SelectedChipDebt.CONTAINER_DEBT -> filteredByQuery.filter { it.containerDebts > 0 }
            else -> filteredByQuery
        }

        filteredByChip
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = emptyList()
    )

    val debtCounts: StateFlow<DebtCounts> = filterDebt
        .map { list ->
            val activeCount = list.count { it.activeDebts > 0 }
            val withoutDebtCount = list.count { it.activeDebts == 0 }
            val totalCount = list.size
            val containerPendingCount = list.sumOf { it.containerDebts }

            DebtCounts(
                active = activeCount,
                withoutDebt = withoutDebtCount,
                total = totalCount,
                containerPending = containerPendingCount
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = DebtCounts(0, 0, 0)
        )

    val totalDebtCounts: StateFlow<DebtCounts> = allDebt
        .map { list ->
            val activeCount = list.count { it.activeDebts > 0 }
            val withoutDebtCount = list.count { it.activeDebts == 0 }
            val totalCount = list.size
            val containerPendingCount = list.sumOf { it.containerDebts }

            DebtCounts(
                active = activeCount,
                withoutDebt = withoutDebtCount,
                total = totalCount,
                containerPending = containerPendingCount
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
            initialValue = DebtCounts(0, 0, 0)
        )


    fun selectChipDebt(chipDebt: SelectedChipDebt) {
        _debtUIState.update { it.copy(selectedChipDebt = chipDebt) }
        resetDebtorPagination()
    }

    fun showDialog(handledButtonDebt: HandledButtonDebt) {
        if (handledButtonDebt == HandledButtonDebt.ADD) {
            clearDebtFields()
            enableUpdate(isUpdate = false)
        }
        _debtUIState.update { debtUIState ->
            debtUIState.copy(
                handleButtonDebt = handledButtonDebt
            )
        }
    }

    fun onValueChanged(newValue: String, field: DebtsField) {
        _debtUIState.update { debtUIState ->
            when (field) {
                FIRST_NAME -> debtUIState.copy(
                    debtsFields = debtUIState.debtsFields.copy(
                        firstName = newValue,
                        firstNameError = null
                    )
                )

                LAST_NAME -> debtUIState.copy(
                    debtsFields = debtUIState.debtsFields.copy(
                        lastName = newValue,
                        lastNameError = null
                    )
                )

                SEARCH -> {
                    debtUIState.copy(
                        searchName = newValue
                    ).also {
                        resetDebtorPagination()
                    }
                }

            }
        }
    }

    fun upsertDebt(isUpdate: Boolean = false, onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = _debtUIState.value.debtsFields

            val idDebt = currentState.idDebt
            val firstName = currentState.firstName
            val lastName = currentState.lastName

            setProcessState(ProcessState.Loading)
            delay(timeMillis = 1000)

            val firstNameError = if (firstName.isBlank()) "Campo vacío" else null
            val lastNameError = if (lastName.isBlank()) "Campo vacío" else null

            val hasError = listOfNotNull(firstNameError, lastNameError).isNotEmpty()

            if (hasError) {
                setProcessState(ProcessState.Idle)
                _debtUIState.update {
                    it.copy(
                        debtsFields = it.debtsFields.copy(
                            firstNameError = firstNameError,
                            lastNameError = lastNameError
                        )
                    )
                }
                return@launch
            }

            try {
                val debtModel = DebtModel(
                    id = idDebt ?: 0,
                    firstName = firstName.trim().lowercase(),
                    lastName = lastName.trim().lowercase()
                )
                setProcessState(ProcessState.Idle)
                if (isUpdate) {
                    debtUseCase.updateDebtor(debtModel)
                } else {
                    debtUseCase.addDebtor(debtModel)
                }
                clearDebtFields()
                resetDebtorPagination()
                showSuccessMessage(if (isUpdate) "Moroso actualizado" else "Moroso agregado")
                onSuccess()

            } catch (e: Exception) {
                _debtUIState.update {
                    it.copy(
                        debtsFields = it.debtsFields.copy(
                            firstNameError = "Campo duplicado en la base de datos",
                            lastNameError = "Campo duplicado en la base de datos"
                        )
                    )
                }
            } finally {
                delay(timeMillis = 500)
                setProcessState(ProcessState.Idle)
            }
        }
    }

    fun payDebt() {
        val detailId = _debtUIState.value.debtDetail.selectedDebtItemToPay?.detailId ?: return
        val saleId = _debtUIState.value.debtDetail.selectedDebtItemToPay?.saleId ?: return

        viewModelScope.launch {
            try {
                debtUseCase.payDebtDetail(detailId = detailId, saleId = saleId)
                showDialog(HandledButtonDebt.DISMISS)
                // Refresh data
                resetUnpaidSalesPagination()
                resetPaidSalesPagination()
                showSuccessMessage("Deuda pagada exitosamente")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun payAllDebts() {
        val currentDebtorId = _debtUIState.value.debtDetail.debtorId ?: return
        viewModelScope.launch {
            try {
                debtUseCase.markAllDebtsAsPaid(currentDebtorId)
                showDialog(HandledButtonDebt.DISMISS)
                // Refresh data
                resetUnpaidSalesPagination()
                resetPaidSalesPagination()
                showSuccessMessage("Todas las deudas activas pagadas")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onPaySingleClicked(item: DebtItem) {
        _debtUIState.update { 
            it.copy(
                debtDetail = it.debtDetail.copy(selectedDebtItemToPay = item)
            )
        }
        showDialog(HandledButtonDebt.PAY_SINGLE)
    }

    fun onPayAllClicked() {
        _debtUIState.update {
            it.copy(
                handleButtonDebt = HandledButtonDebt.PAY_ALL
            )
        }
    }

    fun onReturnContainerClicked(item: com.dailybox.management.presentation.route.screentab.debtScreen.model.ContainerDebtUI) {
        _debtUIState.update {
            it.copy(
                handleButtonDebt = HandledButtonDebt.RETURN_CONTAINER,
                debtDetail = it.debtDetail.copy(selectedContainerToReturn = item)
            )
        }
    }

    fun returnContainer() {
        val containerId = _debtUIState.value.debtDetail.selectedContainerToReturn?.id ?: return
        viewModelScope.launch {
            try {
                debtUseCase.markContainerAsReturned(containerId)
                showDialog(HandledButtonDebt.DISMISS)
                showSuccessMessage("Envase devuelto exitosamente")
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun openFullHistory() {
        _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(showFullHistory = true)) }
    }

    fun closeFullHistory() {
        _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(showFullHistory = false)) }
    }

    fun openFullContainers() {
        _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(showFullContainers = true)) }
    }

    fun closeFullContainers() {
        _debtUIState.update { it.copy(debtDetail = it.debtDetail.copy(showFullContainers = false)) }
    }

    private fun showSuccessMessage(message: String, durationMillis: Long = 2000) {
        viewModelScope.launch {
            _debtUIState.update { state ->
                state.copy(successMessage = message)
            }
            delay(timeMillis = durationMillis)
            _debtUIState.update { state ->
                state.copy(successMessage = null)
            }
        }
    }
}
