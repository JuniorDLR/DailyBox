package com.dailybox.management.presentation.route.screentab.debtScreen


data class DebtUIState(
    val showDialog: Boolean= false,
    val selectedChipDebt: SelectedChipDebt = SelectedChipDebt.ALL
)


enum class SelectedChipDebt {
    ALL,
    ACTIVE,
    PAID

}