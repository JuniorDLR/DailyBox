package com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.usecase.expense.AddExpenseUseCase
import com.dailybox.management.domain.usecase.expense.GetExpensesUseCase
import com.dailybox.management.domain.usecase.expense.UpdateExpenseUseCase
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptDataState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptFields
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptFilterState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptFormState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptUIState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.SelectedChipReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.LocalDate

class ReceiptViewModel(
    private val addExpenseUseCase: AddExpenseUseCase,
    private val updateExpenseUseCase: UpdateExpenseUseCase,
    private val getExpensesUseCase: GetExpensesUseCase
) : ViewModel() {

    private val _receiptUIState = MutableStateFlow(value = ReceiptUIState())
    val receiptUIState: MutableStateFlow<ReceiptUIState> = _receiptUIState

    init {
        getExpenses()
    }

    private fun getExpenses() {
        viewModelScope.launch {
            getExpensesUseCase().collectLatest { expenses ->
                _receiptUIState.update { receiptUIState ->
                    receiptUIState.copy(
                        dataState = receiptUIState.dataState.copy(
                            expenses = expenses
                        )
                    )
                }
                filterExpenses()
            }
        }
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

                val currentDateTime =
                    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                val expense = ExpenseEntity(
                    id = id,
                    description = description,
                    expenseAmount = expenseAmount,
                    movementDate = currentDateTime
                )
                if (id == 0L) {
                    addExpenseUseCase(expense)
                } else {
                    updateExpenseUseCase(expense)
                }
                updateFormState {
                    it.copy(
                        expenseAmountError = null,
                        descriptionError = null,
                        isAddSuccess = true
                    )
                }
            } catch (e: Exception) {
                if (e.message?.contains("CONSTRAINT") == true || e::class.simpleName?.contains("Constraint") == true) {
                    updateFormState { it.copy(descriptionError = "Error: Ya existe un gasto con esa descripción.") }
                } else {
                    updateFormState { it.copy(descriptionError = "Error al guardar: ${e.message}") }
                }
            }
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
                isAddSuccess = false
            )
        }
    }

    fun selectedChip(chip: SelectedChipReceipt) {
        updateFilterState {
            it.copy(selectedChip = chip)
        }
        filterExpenses()
    }

    private fun filterExpenses() {
        val currentState = _receiptUIState.value
        val allExpenses = currentState.dataState.expenses
        val now = Clock.System.now()
        val timeZone = TimeZone.currentSystemDefault()
        val today = now.toLocalDateTime(timeZone).date

        val filtered = when (currentState.filterState.selectedChip) {
            SelectedChipReceipt.ALL -> allExpenses
            SelectedChipReceipt.TODAY -> allExpenses.filter {
                it.movementDate.date == today
            }

            SelectedChipReceipt.THIS_WEEK -> {
                val oneWeekAgo =
                    now.minus(7, DateTimeUnit.DAY, timeZone).toLocalDateTime(timeZone).date
                allExpenses.filter { it.movementDate.date >= oneWeekAgo }
            }

            SelectedChipReceipt.THIS_MONTH -> {
                allExpenses.filter {
                    it.movementDate.month == today.month && it.movementDate.year == today.year
                }
            }

            SelectedChipReceipt.CUSTOM -> {
                val startDate = parseDate(currentState.filterState.startDate)
                val endDate = parseDate(currentState.filterState.endDate)
                if (startDate != null && endDate != null) {
                    allExpenses.filter {
                        val expenseDate = it.movementDate.date
                        expenseDate in startDate..endDate
                    }
                } else {
                    allExpenses // Fallback if parsing fails unexpectedly
                }
            }
        }

        val total = filtered.sumOf { it.expenseAmount }

        updateDataState { state ->
            state.copy(
                filteredExpenses = filtered,
                totalAmount = total
            )
        }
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
        filterExpenses()
    }

    private fun parseDate(dateStr: String): LocalDate? {
        val parts = dateStr.split("/")
        if (parts.size != 3) return null
        return try {
            val day = parts[0].toInt()
            val month = parts[1].toInt()
            val year = parts[2].toInt()
            LocalDate(year, month, day)
        } catch (e: Exception) {
            null
        }
    }

}