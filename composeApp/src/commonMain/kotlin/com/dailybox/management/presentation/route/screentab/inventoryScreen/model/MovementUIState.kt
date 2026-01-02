package com.dailybox.management.presentation.route.screentab.inventoryScreen.model

import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import com.dailybox.management.presentation.authentication.login.ProcessState

data class MovementUIState(
    val idSales: Long? = null,
    val selectedChipMovement: ChipMovement = ChipMovement.ALL,
    val movementFields: MovementFields = MovementFields(),
    val processState: ProcessState = ProcessState.Idle,
    val items: List<InventoryMovementUI> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
    val uiState: UiState = UiState.LOADING
)

data class MovementFields(
    val searchMovement: String = "",
    val fromDate: String = "",
    val toDate: String = "",
    val filterMovementField: FilterMovementField = FilterMovementField.NONE,
    val movementTypeFilter: MovementTypeFilter = MovementTypeFilter(),
)

enum class FilterMovementField {
    NONE,
    FROM_DATE,
    TO_DATE
}

enum class ChipMovement {
    ALL,
    SALES,
    PURCHASE,
    ADJUST;

    fun toMovementString(): String = when (this) {
        ALL -> ""
        SALES -> "Venta"
        PURCHASE -> "Compra"
        ADJUST -> "Ajuste"
    }
}

data class MovementTypeFilter(
    val name: String = "",
    val isSelected: Boolean = false,
    val onTab: ChipMovement = ChipMovement.ALL,
)

