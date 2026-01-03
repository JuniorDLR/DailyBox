package com.dailybox.management.presentation.route.screentab.debtScreen.model

import com.dailybox.management.domain.debt.model.DebtUI
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState

data class DebtUIState(
    val searchName: String = "",
    val selectedChipDebt: SelectedChipDebt = SelectedChipDebt.ALL,
    val sortByRecency: Boolean = false,
    val processState: ProcessState = ProcessState.Idle,
    val handleButtonDebt: HandledButtonDebt = HandledButtonDebt.IDL,
    val debtsFields: DebtsFields = DebtsFields(),
    val isUpdate: Boolean = false,
    val debtorList: DebtorListState = DebtorListState(),
    val debtDetail: DebtDetailState = DebtDetailState(),
    val successMessage: String? = null
)

data class DebtorListState(
    val items: List<DebtUI> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
    val uiState: UiState = UiState.LOADING
)

data class DebtDetailState(
    val debtorId: Long? = null,
    val unpaidSales: PaginatedDebtItems = PaginatedDebtItems(),
    val paidSales: PaginatedDebtItems = PaginatedDebtItems(),
    val containerDebts: List<ContainerDebtUI> = emptyList(),
    val selectedDebtItemToPay: DebtItem? = null,
    val selectedContainerToReturn: ContainerDebtUI? = null,
    val showFullHistory: Boolean = false,
    val showFullContainers: Boolean = false,
    val totalDebt: Double = 0.0,
    val activeDebtCount: Int = 0
)

data class PaginatedDebtItems(
    val items: List<DebtItem> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false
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
