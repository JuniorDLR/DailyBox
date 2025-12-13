package com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.usecase.expense.AddExpenseUseCase
import com.dailybox.management.domain.usecase.expense.GetExpensesUseCase
import com.dailybox.management.domain.usecase.expense.UpdateExpenseUseCase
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
                _receiptUIState.update { 
                    it.copy(expenses = expenses) 
                }
                filterExpenses()
            }
        }
    }

    fun onAmountChange(amount: String) {
        _receiptUIState.update { 
            it.copy(receiptFields = it.receiptFields.copy(amount = amount)) 
        }
    }

    fun onDescriptionChange(description: String) {
        _receiptUIState.update { 
            it.copy(receiptFields = it.receiptFields.copy(description = description)) 
        }
    }

    fun addExpense() {
        val currentState = _receiptUIState.value
        val amount = currentState.receiptFields.amount
        val description = currentState.receiptFields.description
        val id = currentState.receiptFields.id

        viewModelScope.launch {
            try {
                val expenseAmount = amount.toDoubleOrNull() ?: 0.0
                if (expenseAmount <= 0) {
                     _receiptUIState.update { it.copy(addButtonError = "El monto debe ser mayor a 0") }
                     return@launch
                }
                if (description.isBlank()) {
                    _receiptUIState.update { it.copy(addButtonError = "La descripción no puede estar vacía") }
                    return@launch
                }

                val currentDateTime = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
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
                _receiptUIState.update { it.copy(addButtonError = null, isAddSuccess = true) }
            } catch (e: Exception) {
                if (e.message?.contains("CONSTRAINT") == true || e::class.simpleName?.contains("Constraint") == true) {
                     _receiptUIState.update { it.copy(addButtonError = "Error: Ya existe un gasto con esa descripción.") }
                } else {
                     _receiptUIState.update { it.copy(addButtonError = "Error al guardar: ${e.message}") }
                }
            }
        }
    }
    
    fun resetAddSuccess() {
        _receiptUIState.update { 
            it.copy(
                isAddSuccess = false,
                receiptFields = it.receiptFields.copy(id = 0, amount = "", description = "") // Reset fields here
            ) 
        }
    }

    fun clearError() {
        _receiptUIState.update { it.copy(addButtonError = null) }
    }

    fun selectedChip(chip: SelectedChipReceipt) {
        _receiptUIState.update { receiptUIState ->
            receiptUIState.copy(selectedChipReceipt = chip)
        }
        filterExpenses()
    }

    private fun filterExpenses() {
        val currentState = _receiptUIState.value
        val allExpenses = currentState.expenses
        val now = Clock.System.now()
        val timeZone = TimeZone.currentSystemDefault()
        val today = now.toLocalDateTime(timeZone).date

        val filtered = when (currentState.selectedChipReceipt) {
            SelectedChipReceipt.ALL -> allExpenses
            SelectedChipReceipt.TODAY -> allExpenses.filter { 
                it.movementDate.date == today 
            }
            SelectedChipReceipt.THIS_WEEK -> {
                 val oneWeekAgo = now.minus(7, DateTimeUnit.DAY, timeZone).toLocalDateTime(timeZone).date
                 allExpenses.filter { it.movementDate.date >= oneWeekAgo }
            }
            SelectedChipReceipt.THIS_MONTH -> {
                 allExpenses.filter { 
                     it.movementDate.month == today.month && it.movementDate.year == today.year
                 }
            }
            SelectedChipReceipt.CUSTOM -> {
                val startDate = parseDate(currentState.startDateFilter)
                val endDate = parseDate(currentState.endDateFilter)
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

        _receiptUIState.update { 
            it.copy(
                filteredExpenses = filtered,
                totalAmount = total
            )
        }
    }

    fun changeFilterDate() {
        _receiptUIState.update { state ->
            state.copy(showFilterCustom = !state.showFilterCustom)
        }
    }

    fun startEditing(expense: ExpenseEntity) {
        _receiptUIState.update {
            it.copy(
                receiptFields = it.receiptFields.copy(
                    id = expense.id,
                    amount = expense.expenseAmount.toString(),
                    description = expense.description
                )
            )
    }
    }

    fun onStartDateFilterChange(date: String) {
        _receiptUIState.update {
            it.copy(startDateFilter = date, customFilterError = null)
        }
    }

    fun onEndDateFilterChange(date: String) {
        _receiptUIState.update {
            it.copy(endDateFilter = date, customFilterError = null)
        }
    }

    fun applyCustomDateFilter() {
        val currentState = _receiptUIState.value
        val startDateStr = currentState.startDateFilter
        val endDateStr = currentState.endDateFilter

        val startDate = parseDate(startDateStr)
        val endDate = parseDate(endDateStr)

        if (startDate == null || endDate == null) {
            _receiptUIState.update { it.copy(customFilterError = "Formato inválido (dd/mm/aaaa)") }
            return
        }

        if (startDate > endDate) {
            _receiptUIState.update { it.copy(customFilterError = "Fecha inicio debe ser menor a fin") }
            return
        }

        _receiptUIState.update { 
            it.copy(
                selectedChipReceipt = SelectedChipReceipt.CUSTOM,
                showFilterCustom = false // Hide filter panel after applying
            ) 
        }
        filterExpenses()
    }

    private fun parseDate(dateStr: String): LocalDate? {
        // Simple parser for dd/MM/yyyy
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