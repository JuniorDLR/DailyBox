package com.dailybox.management.presentation.route.screentab.inventoryScreen.model

import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class MovementUIState(
    val idSales: Long? = null,
    val selectedChipMovement: ChipMovement = ChipMovement.ALL,
    val movementFields: MovementFields = MovementFields(),
    val uiState: UiState = UiState.LOADING
)

data class MovementFields(
    val movementType: MovementType = MovementType.IDL,
    val description: String = "",
    val amount: Int = 0,
    val movementDate: LocalDateTime = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()),
    val total: Double? = null
)


enum class MovementType {
    ADJUSTMENT, SALE, PURCHASE, IDL
}


enum class ChipMovement {
    ALL,
    SALES,
    PURCHASE,
    ADJUST
}

