package com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.domain.usecase.expense.AddExpenseUseCase
import com.dailybox.management.domain.usecase.expense.GetExpensesUseCase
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

class ReceiptViewModel(
    private val addExpenseUseCase: AddExpenseUseCase,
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
                    description = description,
                    expenseAmount = expenseAmount,
                    movementDate = currentDateTime
                )
                addExpenseUseCase(expense)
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
                receiptFields = it.receiptFields.copy(amount = "", description = "") // Reset fields here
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

}