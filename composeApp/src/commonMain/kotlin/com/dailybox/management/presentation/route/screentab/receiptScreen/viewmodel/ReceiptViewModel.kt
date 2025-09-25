package com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel

import androidx.lifecycle.ViewModel
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptUIState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.SelectedChipReceipt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

class ReceiptViewModel : ViewModel() {

    private val _receiptUIState = MutableStateFlow(value = ReceiptUIState())
    val receiptUIState: MutableStateFlow<ReceiptUIState> = _receiptUIState


    fun selectedChip(chip: SelectedChipReceipt) {
        _receiptUIState.update { receiptUIState ->
            receiptUIState.copy(selectedChipReceipt = chip)
        }

    }

    fun changeFilterDate() {
        _receiptUIState.update { state ->
            state.copy(showFilterCustom = !state.showFilterCustom)
        }
    }

}