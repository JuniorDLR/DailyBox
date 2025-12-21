package com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.data.repository.SalesRepository
import com.dailybox.management.presentation.route.screentab.dashboardScreen.model.DashboardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

class DashboardViewModel(
    private val salesRepository: SalesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        getDailySales()
    }

    private fun getDailySales() {
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        viewModelScope.launch {
            salesRepository.getDailySalesSummary(date = now).collect { summary ->
                _uiState.update {
                    it.copy(
                        dailySalesTotal = summary.total,
                        dailySalesCount = summary.count
                    )
                }
            }
        }
        viewModelScope.launch {
            salesRepository.getDebtorsCountWithPendingPayments().collect { count ->
                _uiState.update { it.copy(debtorsCount = count) }
            }
        }
        viewModelScope.launch {
            salesRepository.getTopDebtors().collect { debtors ->
                _uiState.update { it.copy(topDebtors = debtors) }
            }
        }
    }

}
