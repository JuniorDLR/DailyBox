package com.dailybox.management.presentation.route.screentab.receiptScreen.model

import com.dailybox.management.data.entities.ExpenseEntity

data class ReceiptUIState(
    val dataState: ReceiptDataState = ReceiptDataState(),
    val filterState: ReceiptFilterState = ReceiptFilterState(),
    val formState: ReceiptFormState = ReceiptFormState()
)

data class ReceiptDataState(
    val expenses: List<ExpenseEntity> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val totalAmount: Double = 0.0,
    val items: List<ExpenseEntity> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null
)

data class ReceiptFilterState(
    val selectedChip: SelectedChipReceipt = SelectedChipReceipt.TODAY,
    val showCustomRange: Boolean = false,
    val startDate: String = "",
    val endDate: String = "",
    val error: String? = null,

)

data class ReceiptFormState(
    val fields: ReceiptFields = ReceiptFields(),
    val expenseAmountError: String? = null,
    val descriptionError: String? = null,
    val generalError: String? = null,
    val isAddSuccess: Boolean = false,
    val isLoading: Boolean = false
)

data class ReceiptFields(
    val id: Long = 0,
    val amount: String = "",
    val description: String = ""
)

enum class SelectedChipReceipt {
    ALL,
    THIS_WEEK,
    THIS_MONTH,
    TODAY,
    CUSTOM

}

enum class FilterReceiptField {
    START_DATE, END_DATE
}