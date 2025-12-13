package com.dailybox.management.presentation.route.screentab.receiptScreen.model

import com.dailybox.management.data.entities.ExpenseEntity

data class ReceiptUIState(
    val selectedChipReceipt: SelectedChipReceipt = SelectedChipReceipt.TODAY,
    val showFilterCustom: Boolean = false,
    val expenses: List<ExpenseEntity> = emptyList(),
    val filteredExpenses: List<ExpenseEntity> = emptyList(),
    val totalAmount: Double = 0.0,
    val addButtonError: String? = null,
    val isAddSuccess: Boolean = false,
    val receiptFields: ReceiptFields = ReceiptFields(),
    val startDateFilter: String = "",
    val endDateFilter: String = "",
    val customFilterError: String? = null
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