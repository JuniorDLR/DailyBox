package com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.debt.DebtUseCase
import com.dailybox.management.domain.debt.model.DebtModel
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.debtScreen.DebtUIState
import com.dailybox.management.presentation.route.screentab.debtScreen.DebtsField
import com.dailybox.management.presentation.route.screentab.debtScreen.SelectedChipDebt
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DebtViewModel(
    private val debtUseCase: DebtUseCase
) : ViewModel() {

    private val _debtUIState = MutableStateFlow(DebtUIState())
    val debtUIState: StateFlow<DebtUIState> = _debtUIState

    private fun setProcessState(state: ProcessState) {
        _debtUIState.update { it.copy(processState = state) }
    }


    private fun clearDebtFields() {
        _debtUIState.update {
            it.copy(
                debtsFields = it.debtsFields.copy(
                    firstName = "",
                    lastName = "",
                    firstNameError = null,
                    lastNameError = null
                )
            )
        }
    }

    fun selectChipDebt(chipDebt: SelectedChipDebt) {
        _debtUIState.update { it.copy(selectedChipDebt = chipDebt) }
    }

    fun showDialog(showDialog: Boolean) {
        _debtUIState.update { it.copy(showDialog = showDialog) }
    }

    fun onValueChanged(newValue: String, field: DebtsField) {
        _debtUIState.update { debtUIState ->
            when (field) {
                DebtsField.FIRST_NAME -> debtUIState.copy(
                    debtsFields = debtUIState.debtsFields.copy(
                        firstName = newValue,
                        firstNameError = null
                    )
                )

                DebtsField.LAST_NAME -> debtUIState.copy(
                    debtsFields = debtUIState.debtsFields.copy(
                        lastName = newValue,
                        lastNameError = null
                    )
                )
            }
        }
    }

    fun insertDebt(onSuccess: () -> Unit) {
        viewModelScope.launch {
            val currentState = _debtUIState.value.debtsFields
            val firstName = currentState.firstName
            val lastName = currentState.lastName

            setProcessState(ProcessState.Loading)
            delay(timeMillis = 1000)

            val firstNameError = if (firstName.isBlank()) "Campo vacío" else null
            val lastNameError = if (lastName.isBlank()) "Campo vacío" else null

            val hasError = listOfNotNull(firstNameError, lastNameError).isNotEmpty()

            if (hasError) {
                setProcessState(ProcessState.Idle)
                _debtUIState.update {
                    it.copy(
                        debtsFields = it.debtsFields.copy(
                            firstNameError = firstNameError,
                            lastNameError = lastNameError
                        )
                    )
                }
                return@launch
            }

            try {
                val debtModel = DebtModel(
                    id = 0,
                    firstName = firstName.trim().lowercase(),
                    lastName = lastName.trim().lowercase()
                )
                setProcessState(ProcessState.Idle)
                debtUseCase.addDebtor(debtModel)
                clearDebtFields()
                onSuccess()

            } catch (e: Exception) {
                _debtUIState.update {
                    it.copy(
                        debtsFields = it.debtsFields.copy(
                            firstNameError = "Campo duplicado en la base de datos",
                            lastNameError = "Campo duplicado en la base de datos"
                        )
                    )
                }
            } finally {
                delay(timeMillis = 500)
                setProcessState(ProcessState.Idle)
            }
        }
    }
}
