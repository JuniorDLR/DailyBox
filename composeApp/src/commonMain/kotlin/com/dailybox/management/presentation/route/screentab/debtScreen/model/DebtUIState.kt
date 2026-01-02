package com.dailybox.management.presentation.route.screentab.debtScreen.model

import com.dailybox.management.domain.debt.model.DebtUI
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState

data class DebtUIState(
    val searchName: String = "",
    val isUpdate: Boolean = false,
    val debtsFields: DebtsFields = DebtsFields(),
    val selectedChipDebt: SelectedChipDebt = SelectedChipDebt.ALL,
    val processState: ProcessState = ProcessState.Idle,
    val uiState: UiState = UiState.LOADING,
    val handleButtonDebt: HandledButtonDebt = HandledButtonDebt.IDL,
    val debtDetails: List<DebtItem> = emptyList(),
    val debtDetailTotal: Double = 0.0,
    val debtDetailActiveCount: Int = 0,
    val selectedDebtItemToPay: DebtItem? = null,
    val containerDebts: List<ContainerDebtUI> = emptyList(),
    val selectedContainerToReturn: ContainerDebtUI? = null,
    val showFullHistory: Boolean = false,
    val showFullContainers: Boolean = false,
    val items: List<DebtUI> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
    val sortByRecency: Boolean = false,
    val debtDetailsItems: List<DebtItem> = emptyList(),
    val debtDetailsLoading: Boolean = false,
    val debtDetailsEndReached: Boolean = false,
    val paidSalesItems: List<DebtItem> = emptyList(),
    val paidSalesLoading: Boolean = false,
    val paidSalesEndReached: Boolean = false
)


data class DebtsFields(
    val idDebt: Long? = null,
    val fullName: String = "",
    val firstName: String = "",
    val firstNameError: String? = null,
    val lastName: String = "",
    val lastNameError: String? = null
)

enum class SelectedChipDebt {
    ALL,
    ACTIVE,
    WITHOUT_DEBT,
    CONTAINER_DEBT
}

enum class DebtsField {
    FIRST_NAME,
    LAST_NAME,
    SEARCH
}

enum class HandledButtonDebt {
    IDL,
    ADD,
    EDIT,
    DISMISS,
    PAY_SINGLE,
    PAY_ALL,
    RETURN_CONTAINER
}

data class DebtCounts(
    val active: Int,
    val withoutDebt: Int,
    val total: Int,
    val containerPending: Int = 0
)
