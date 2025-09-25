package com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel

import androidx.lifecycle.ViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesType
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesUIState
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SelectedChipSales
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class SalesViewModel : ViewModel() {


    private val _salesUIState = MutableStateFlow(value = SalesUIState())
    val salesUIState: StateFlow<SalesUIState> = _salesUIState

    fun selectChipDebt(chip: SelectedChipSales) {
        _salesUIState.update { salesUIState ->
            salesUIState.copy(selectedChipSales = chip)
        }
    }

    fun selectSalesType(salesType: SalesType){
        _salesUIState.update { salesUIState ->
            salesUIState.copy(salesType = salesType)
        }
    }
}