package com.dailybox.management.presentation.route.screentab.salesScreen.model

import com.dailybox.management.presentation.authentication.login.ProcessState


data class SalesUIState(
    val isClick: Boolean = false,
    val idClient: Long? = null,
    val isUpdate: Boolean = false,
    val salesField: SalesField = SalesField(),
    val selectedChipSales: SelectedChipSales = SelectedChipSales.ALL,
    val salesType: SalesType = SalesType.CASH,
    val processState: ProcessState = ProcessState.Idle,
    val cartItems: List<SalesField> = emptyList(),
    val cartItemsError: String? = null
)

data class ValidateField<T>(
    val value: T? = null,
    val error: String? = null
)

data class SalesField(
    val idProduct: ValidateField<Long> = ValidateField(),
    val searchProductClick: ValidateField<String> = ValidateField(),
    val searchClientClick: ValidateField<String> = ValidateField(),
    val priceForUnits: ValidateField<Double> = ValidateField(),
    val priceForBox: ValidateField<Double> = ValidateField(),
    val typeOfUnit: ValidateField<TypeOfUnit> = ValidateField(value = TypeOfUnit.IDL),
    val amount: ValidateField<Int> = ValidateField(),
    val subtotal: ValidateField<Double> = ValidateField(),
    val total: ValidateField<Double> = ValidateField(),
    val isBaseOfDeb: ValidateField<Boolean> = ValidateField(value = false),
    val stockAvailable: ValidateField<Int> = ValidateField()
)


enum class TypeOfUnit {
    IDL,
    UNIT,
    BOX;

    fun toSaleString(): String = when (this) {
        IDL -> "Seleccione un tipo"
        UNIT -> "Unidad"
        BOX -> "Cajilla"

    }
}

enum class SelectedChipSales {
    ALL,
    CASH,
    CREDIT,
    PAID,
}

enum class SaleField {
    CHIP,
    INCREASE,
    DECREASE,
    TYPE_UNIT,
    BASE_OF_DEBT
}

enum class SalesType {
    CREDIT,
    CASH
}