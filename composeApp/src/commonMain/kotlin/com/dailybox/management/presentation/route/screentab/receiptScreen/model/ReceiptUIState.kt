package com.dailybox.management.presentation.route.screentab.receiptScreen.model


data class ReceiptUIState(
    val selectedChipReceipt: SelectedChipReceipt = SelectedChipReceipt.TODAY,
    val showFilterCustom: Boolean = false
)

enum class SelectedChipReceipt {
    ALL,
    THIS_WEEK,
    THIS_MONTH,
    TODAY

}