package com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel


import androidx.lifecycle.ViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.DebtUIState
import com.dailybox.management.presentation.route.screentab.debtScreen.SelectedChipDebt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update

class DebtViewModel : ViewModel() {

    private val _debtUIState = MutableStateFlow(value = DebtUIState())
    val debtUIState: StateFlow<DebtUIState> = _debtUIState

    fun selectChipDebt(chipDebt: SelectedChipDebt) {
        _debtUIState.update { debtUIState ->
            debtUIState.copy(selectedChipDebt = chipDebt)
        }
    }

    fun showDialog(showDialog: Boolean){
        _debtUIState.update { debtUIState ->
            debtUIState.copy(showDialog =showDialog )
        }
    }
}