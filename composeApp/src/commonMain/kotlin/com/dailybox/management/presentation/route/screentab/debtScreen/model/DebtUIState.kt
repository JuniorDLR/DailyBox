package com.dailybox.management.presentation.route.screentab.debtScreen.model

import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.debtScreen.DebtItem
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState

data class DebtUIState(
    val searchName: String = "",
    val showDialog: Boolean = false,
    val isUpdate: Boolean = false,
    val debtsFields: DebtsFields = DebtsFields(),
    val selectedChipDebt: SelectedChipDebt = SelectedChipDebt.ALL,
    val processState: ProcessState = ProcessState.Idle,
    val uiState: UiState = UiState.LOADING,
    val debtDetails: List<DebtItem> = emptyList(),
    val debtDetailTotal: Double = 0.0,
    val debtDetailActiveCount: Int = 0
)



data class DebtsFields(
    val firstName: String = "",
    val firstNameError: String? = null,
    val lastName: String = "",
    val lastNameError: String? = null
)

enum class SelectedChipDebt {
    ALL,
    ACTIVE,
    WITHOUT_DEBT
}

enum class DebtsField {
    FIRST_NAME,
    LAST_NAME,
    SEARCH
}

data class DebtCounts(
    val active: Int,
    val withoutDebt: Int,
    val total: Int
)
