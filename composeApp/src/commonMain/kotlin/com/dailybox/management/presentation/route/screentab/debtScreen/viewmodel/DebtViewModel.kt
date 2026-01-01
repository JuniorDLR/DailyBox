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
import kotlinx.datetime.toLocalDateTime

class DebtViewModel(
    private val debtUseCase: DebtUseCase
) : ViewModel() {

    private val _debtUIState = MutableStateFlow(DebtUIState())
    val debtUIState: StateFlow<DebtUIState> = _debtUIState

    private val allDebt: Flow<List<DebtUI>> = debtUseCase.getDebtorsByRecency()
    private fun setProcessState(state: ProcessState) {
        _debtUIState.update { it.copy(processState = state) }
    }


    private fun clearDebtFields() {
        _debtUIState.update {
            it.copy(
                debtsFields = it.debtsFields.copy(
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
        if (idDebt != null) {
            viewModelScope.launch {

                launch {
                    debtUseCase.getDebtorsWithSales(idDebtor = idDebt.idDebt)
                        .collect { listaDeDeudores ->
                            if (listaDeDeudores.isNotEmpty()) {
                                val debt = listaDeDeudores.first()
                                _debtUIState.update {
                                    it.copy(
                                        debtsFields = it.debtsFields.copy(
                                            idDebt = debt.debtor.id,
                                            fullName= "${debt.debtor.firstName} ${debt.debtor.lastName}",
                                            firstName = debt.debtor.firstName,
                                            lastName = debt.debtor.lastName
                                        )
                                    )
                                }
                            }
                        }
                }


                launch {
                    debtUseCase.getDebtDetails(debtorId = idDebt.idDebt).collect { details ->

                        val activeCount = details.count { it.isPaid == false }
                        val totalActiveDebt =
                            details.filter { it.isPaid == false }.sumOf { it.total ?: 0.0 }

                        val historyItems = details
                            .filter { it.isPaid == false } // Filter unpaid items
                            .map { item ->
                            val date =
                                kotlinx.datetime.Instant.fromEpochMilliseconds(item.saleDate ?: 0L)
                                    .toLocalDateTime(kotlinx.datetime.TimeZone.currentSystemDefault())
                            val dateStr = "${DateUtils.formatDateDDMMYYYY(date)} ${DateUtils.formatTime12Hour(date.hour, date.minute)}"
                            DebtItem(
                                detailId = item.detailId ?: 0L,
                                saleId = item.idSale ?: 0L,
                                product = "${item.productName} ${item.productMeasure}",
                                quantity = item.quantity ?: 0,
                                date = dateStr,
                                total = item.total ?: 0.0,

                                )
                        }

                        _debtUIState.update {
                            it.copy(
                                debtDetails = historyItems,
                                debtDetailTotal = totalActiveDebt,
                                debtDetailActiveCount = activeCount
                            )
                        }
                    }
                }

                launch {
                    debtUseCase.getPendingContainerDebts(debtorId = idDebt.idDebt).collect { containers ->
                        val containerItems = containers.map { item ->
                            val dateStr = "${DateUtils.formatDateDDMMYYYY(item.debtDate)} ${DateUtils.formatTime12Hour(item.debtDate.hour, item.debtDate.minute)}"
                            com.dailybox.management.presentation.route.screentab.debtScreen.model.ContainerDebtUI(
                                id = item.id,
                                productName = "${item.productName} ${item.productMeasure}",
                                quantity = item.amount,
                                date = dateStr
                            )
                        }
                        _debtUIState.update {
                            it.copy(containerDebts = containerItems)
                        }
                    }
                }
            }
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
    }

    fun showDialog(handledButtonDebt: HandledButtonDebt) {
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
                    )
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
        val detailId = _debtUIState.value.selectedDebtItemToPay?.detailId ?: return
        val saleId = _debtUIState.value.selectedDebtItemToPay?.saleId ?: return

        viewModelScope.launch {
            try {
                debtUseCase.payDebtDetail(detailId = detailId, saleId = saleId)
                showDialog(HandledButtonDebt.DISMISS)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun payAllDebts() {
        val currentDebtorId = _debtUIState.value.debtsFields.idDebt ?: return
        viewModelScope.launch {
            try {
                debtUseCase.markAllDebtsAsPaid(currentDebtorId)
                showDialog(HandledButtonDebt.DISMISS)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun onPaySingleClicked(item: DebtItem) {
        _debtUIState.update {
            it.copy(
                handleButtonDebt = HandledButtonDebt.PAY_SINGLE,
                selectedDebtItemToPay = item
            )
        }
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
                selectedContainerToReturn = item
            )
        }
    }

    fun returnContainer() {
        val containerId = _debtUIState.value.selectedContainerToReturn?.id ?: return
        viewModelScope.launch {
            try {
                debtUseCase.markContainerAsReturned(containerId)
                showDialog(HandledButtonDebt.DISMISS)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun openFullHistory() {
        _debtUIState.update { it.copy(showFullHistory = true) }
    }

    fun closeFullHistory() {
        _debtUIState.update { it.copy(showFullHistory = false) }
    }

    fun openFullContainers() {
        _debtUIState.update { it.copy(showFullContainers = true) }
    }

    fun closeFullContainers() {
        _debtUIState.update { it.copy(showFullContainers = false) }
    }
}
