package com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.expense.ExpenseUseCase
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptDataState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptFields
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptFilterState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptFormState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptUIState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.SelectedChipReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.distinctUntilChanged
import com.dailybox.management.util.DefaultPaginator
import kotlinx.coroutines.launch
import kotlinx.coroutines.ExperimentalCoroutinesApi
import com.dailybox.management.util.DateUtils
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.datetime.LocalDate
import androidx.paging.PagingData
import androidx.paging.cachedIn
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import com.dailybox.management.domain.sale.SaleUseCase

class ReceiptViewModel(
    private val expenseUseCase: ExpenseUseCase,
    private val saleUseCase: SaleUseCase
) : ViewModel() {

    private val _receiptUIState = MutableStateFlow(value = ReceiptUIState())
    val receiptUIState: MutableStateFlow<ReceiptUIState> = _receiptUIState

    @OptIn(ExperimentalCoroutinesApi::class)
    val receiptPagingFlow: Flow<PagingData<ExpenseEntity>> = combine(
        receiptUIState.map { it.filterState.selectedChip }.distinctUntilChanged(),
        receiptUIState.map { it.filterState.startDate }.distinctUntilChanged(),
        receiptUIState.map { it.filterState.endDate }.distinctUntilChanged()
    ) { chip: SelectedChipReceipt, start: String, end: String ->
        Triple(chip, start, end)
    }.flatMapLatest { (chip, start, end) ->
        val (fromDate, toDate) = when (chip) {
            SelectedChipReceipt.TODAY -> DateUtils.getTodayRange()
            SelectedChipReceipt.THIS_WEEK -> DateUtils.getThisWeekRange()
            SelectedChipReceipt.THIS_MONTH -> DateUtils.getThisMonthRange()
            SelectedChipReceipt.ALL -> Pair(null, null)
            SelectedChipReceipt.CUSTOM -> {
                val s = parseDate(start)?.let { DateUtils.getStartOfDay(it) }
                val e = parseDate(end)?.let { DateUtils.getEndOfDay(it) }
                Pair(s, e)
            }
        }
        expenseUseCase.getExpensesPager(fromDate, toDate).flow
    }
    .cachedIn(viewModelScope)




    private val paginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            updateDataState { it.copy(isLoading = isLoading) }
        },
        onRequest = { nextOffset ->
            try {
                val chip = receiptUIState.value.filterState.selectedChip
                
                val (fromDate, toDate) = when (chip) {
                    SelectedChipReceipt.TODAY -> DateUtils.getTodayRange()
                    SelectedChipReceipt.THIS_WEEK -> DateUtils.getThisWeekRange()
                    SelectedChipReceipt.THIS_MONTH -> DateUtils.getThisMonthRange()
                    SelectedChipReceipt.ALL -> Pair(null, null)
                    SelectedChipReceipt.CUSTOM -> {
                        val start = parseDate(receiptUIState.value.filterState.startDate)?.let { DateUtils.getStartOfDay(it) }
                        val end = parseDate(receiptUIState.value.filterState.endDate)?.let { DateUtils.getEndOfDay(it) }
                        Pair(start, end)
                    }
                }

                suspend {
                    expenseUseCase.getExpensesManualPaged(
                        fromDate = fromDate,
                        toDate = toDate,
                        limit = 20,
                        offset = nextOffset
                    )
                }.let { 
                    Result.success(it.invoke())
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { items ->
            receiptUIState.value.dataState.items.size + items.size
        },
        onError = { error ->
            updateDataState { it.copy(error = error?.message ?: "Unknown error") }
        },
        onSuccess = { items, _ ->
            updateDataState {
                it.copy(
                    items = it.items + items,
                    endReached = items.size < 20,
                    error = null
                )
            }
        }
    )

    init {
        loadNextItems()
        observeTotalAmount()
    }

    private fun observeTotalAmount() {
        viewModelScope.launch {
            combine(
                receiptUIState.map { it.filterState.selectedChip }.distinctUntilChanged(),
                receiptUIState.map { it.filterState.startDate }.distinctUntilChanged(),
                receiptUIState.map { it.filterState.endDate }.distinctUntilChanged()
            ) { chip: SelectedChipReceipt, start: String, end: String ->
                Triple(chip, start, end)
            }.collectLatest { (chip, start, end) ->
                val (fromDate, toDate) = when (chip) {
                    SelectedChipReceipt.TODAY -> DateUtils.getTodayRange()
                    SelectedChipReceipt.THIS_WEEK -> DateUtils.getThisWeekRange()
                    SelectedChipReceipt.THIS_MONTH -> DateUtils.getThisMonthRange()
                    SelectedChipReceipt.ALL -> Pair(null, null)
                    SelectedChipReceipt.CUSTOM -> {
                        val s = parseDate(start)?.let { DateUtils.getStartOfDay(it) }
                        val e = parseDate(end)?.let { DateUtils.getEndOfDay(it) }
                        Pair(s, e)
                    }
                }
                
                expenseUseCase.getTotalExpensesAmount(fromDate, toDate).collectLatest { total ->
                    updateDataState { it.copy(totalAmount = total ?: 0.0) }
                }
            }
        }
    }


    fun loadNextItems() {
        viewModelScope.launch {
            paginator.loadNextItems()
        }
    }

    private fun resetPagination() {
        updateDataState {
            it.copy(
                items = emptyList(),
                endReached = false,
                error = null
            )
        }
        paginator.reset()
        loadNextItems()
    }

    fun onAmountChange(amount: String) {
        updateFields { it.copy(amount = amount) }
    }

    fun onDescriptionChange(description: String) {
        updateFields { it.copy(description = description) }
    }


    private fun updateFormState(update: (ReceiptFormState) -> ReceiptFormState) {
        _receiptUIState.update { currentState ->
            currentState.copy(
                formState = update(currentState.formState)
            )
        }
    }

    private fun updateDataState(update: (ReceiptDataState) -> ReceiptDataState) {
        _receiptUIState.update { currentState ->
            currentState.copy(
                dataState = update(currentState.dataState)
            )
        }
    }


    private fun updateFields(update: (ReceiptFields) -> ReceiptFields) {
        _receiptUIState.update { currentState ->
            currentState.copy(
                formState = currentState.formState.copy(
                    fields = update(currentState.formState.fields)
                )
            )
        }
    }


    private fun updateFilterState(update: (ReceiptFilterState) -> ReceiptFilterState) {
        _receiptUIState.update { currentState ->
            currentState.copy(
                filterState = update(currentState.filterState)
            )
        }
    }

    fun addExpense() {
        val currentState = _receiptUIState.value
        val amount = currentState.formState.fields.amount
        val description = currentState.formState.fields.description
        val id = currentState.formState.fields.id

        viewModelScope.launch {
            try {
                val expenseAmount = amount.toDoubleOrNull() ?: 0.0
                if (expenseAmount <= 0) {
                    updateFormState { it.copy(expenseAmountError = "El monto debe ser mayor a 0") }
                    return@launch
                }
                if (description.isBlank()) {
                    updateFormState { it.copy(descriptionError = "La descripción no puede estar vacía") }
                    return@launch
                }

                updateFormState { it.copy(isLoading = true) }
                kotlinx.coroutines.delay(1000)

                val currentDateTime = DateUtils.now()

                // Validate Available Balance (Cash Flow - TODAY ONLY)
                val (start, end) = DateUtils.getTodayRange()
                
                val totalSalesSummary = saleUseCase.getSalesSummary(start, end).first()
                val currentTotalExpenses = expenseUseCase.getTotalExpensesAmount(start, end).first() ?: 0.0
                
                val totalSales = totalSalesSummary.total
                var availableBalance: Double = totalSales - currentTotalExpenses

                // If editing, add back the original expense amount to available balance
                // If editing, add back the original expense amount to available balance
                if (id != 0L) {
                    val originalExpense = expenseUseCase.getExpenseById(id)

                    if (originalExpense != null) {
                        val originalDate = originalExpense.movementDate
                        val isOriginalFromToday = originalDate >= start && originalDate <= end
                        
                        if (isOriginalFromToday) {
                             availableBalance += originalExpense.expenseAmount
                        }
                    }
                }

                if (availableBalance < expenseAmount) {
                     updateFormState { it.copy(isLoading = false, generalError = "⚠️ No hay suficiente dinero en caja (HOY).\nSaldo: $${availableBalance}\nGasto: $${expenseAmount}", descriptionError = null, expenseAmountError = null) }
                     return@launch
                }

                val expense = ExpenseEntity(
                    id = id,
                    description = description,
                    expenseAmount = expenseAmount,
                    movementDate = currentDateTime
                )
                if (id == 0L) {
                    expenseUseCase.addExpense(expense)
                } else {
                    expenseUseCase.updateExpense(expense)
                }
                updateFormState {
                    it.copy(
                        expenseAmountError = null,
                        descriptionError = null,
                        isAddSuccess = true,
                        isLoading = false
                    )
                }
                resetPagination()
            } catch (e: Exception) {
                updateFormState { it.copy(isLoading = false) }
                if (e.message?.contains("CONSTRAINT") == true || e::class.simpleName?.contains("Constraint") == true) {
                    updateFormState { it.copy(descriptionError = "Error: Ya existe un gasto con esa descripción.") }
                } else {
                    updateFormState { it.copy(descriptionError = "Error al guardar: ${e.message}") }
                }
            }
        }
    }

    fun clearFields() {
         updateFields {
            it.copy(
                id = 0,
                amount = "",
                description = ""
            )
        }
    }

    fun resetAddSuccess() {
        updateFormState {
            it.copy(
                isAddSuccess = false,
                fields = it.fields.copy(
                    id = 0,
                    amount = "",
                    description = ""
                ) // Reset fields here
            )
        }
    }

    fun clearError() {
        updateFormState {
            it.copy(
                expenseAmountError = null,
                descriptionError = null,
                generalError = null,
                isAddSuccess = false
            )
        }
    }

    fun selectedChip(chip: SelectedChipReceipt) {
        updateFilterState {
            it.copy(selectedChip = chip)
        }
        resetPagination()
    }


    fun changeFilterDate() {
        updateFilterState { state ->
            state.copy(showCustomRange = !state.showCustomRange)
        }
    }

    fun startEditing(expense: ExpenseEntity) {
        updateFields { state ->
            state.copy(
                id = expense.id,
                amount = expense.expenseAmount.toString(),
                description = expense.description
            )
        }
    }

    fun onStartDateFilterChange(date: String) {
        updateFilterState { state ->
            state.copy(startDate = date)
        }
    }

    fun onEndDateFilterChange(date: String) {
        updateFilterState { state ->
            state.copy(endDate = date)
        }
    }

    fun applyCustomDateFilter() {
        val currentState = _receiptUIState.value
        val startDateStr = currentState.filterState.startDate
        val endDateStr = currentState.filterState.endDate

        val startDate = parseDate(startDateStr)
        val endDate = parseDate(endDateStr)

        if (startDate == null || endDate == null) {
            updateFilterState { state -> state.copy(error = "Formato inválido (dd/mm/aaaa)") }
            return
        }

        if (startDate > endDate) {
            updateFilterState { state -> state.copy(error = "Fecha inicio debe ser menor a fin") }
            return
        }

        updateFilterState { state ->
            state.copy(
                selectedChip = SelectedChipReceipt.CUSTOM,
                showCustomRange = false
            )
        }
        resetPagination()
    }

    private fun parseDate(dateStr: String): LocalDate? {
        return DateUtils.parseSpanishDateToLocalDateTime(dateStr)?.date
    }

}