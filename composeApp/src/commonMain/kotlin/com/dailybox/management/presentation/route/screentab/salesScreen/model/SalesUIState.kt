package com.dailybox.management.presentation.route.screentab.salesScreen.model

import com.dailybox.management.data.relations.DetailWithProduct
import com.dailybox.management.data.relations.SaleWithClient
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState



data class SalesUIState(
    // General state
    val isClick: Boolean = false,
    val isUpdate: Boolean = false,
    val processState: ProcessState = ProcessState.Idle,
    val isActionSuccessful: Boolean = false,
    val uiState: UiState = UiState.LOADING,
    val activeSaleId: Long? = null,
    
    // Sales form fields
    val salesField: SalesField = SalesField(),
    val idClient: Long? = null,
    val salesType: SalesType = SalesType.CASH,
    val cartItems: List<SalesField> = emptyList(),
    val cartItemsError: String? = null,
    val validationErrorDialog: String? = null,
    val originalDetails: List<DetailWithProduct> = emptyList(),
    
    // Filter fields
    val selectedChipSales: SelectedChipSales = SelectedChipSales.ALL,
    val fromDate: String = "",
    val toDate: String = "",
    val filterSaleField: FilterSaleField = FilterSaleField.NONE,
    
    // Paging state
    val items: List<SaleWithClient> = emptyList(),
    val isLoading: Boolean = false,
    val endReached: Boolean = false,
    val error: String? = null,
    
    // Detail screen fields
    val saleDetailData: SaleDetailData = SaleDetailData(),
    val showDeleteDialog: Boolean = false
)

data class SaleDetailData(
    val saleDetails: List<DetailWithProduct> = emptyList(),
    val saleDate: String = "",
    val clientName: String = "",
    val saleTotal: Double = 0.0,
    val isCredit: Boolean = false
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
    val stockAvailable: ValidateField<Int> = ValidateField(),
    val unitsPerBox: Int? = null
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
    CREDIT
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

enum class FilterSaleField {
    NONE,
    FROM_DATE,
    TO_DATE
}