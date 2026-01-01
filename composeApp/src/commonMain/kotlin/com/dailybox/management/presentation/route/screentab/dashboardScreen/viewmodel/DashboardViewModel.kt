package com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.presentation.route.screentab.dashboardScreen.model.DashboardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.dailybox.management.domain.debt.DebtUseCase
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.util.DateUtils

class DashboardViewModel(
    private val saleUseCase: SaleUseCase,
    private val debtUseCase: DebtUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        getDailySales()
    }

    private fun getDailySales() {

        val now = DateUtils.now()

        viewModelScope.launch {
            saleUseCase.getDailySalesSummary(date = now).collect { summary ->
                _uiState.update {
                    it.copy(
                        dailySalesTotal = summary.total,
                        dailySalesCount = summary.count
                    )
                }
            }
        }

        val weekRange = DateUtils.getThisWeekRange()

        viewModelScope.launch {
            saleUseCase.getWeeklySalesSummary(weekRange.first, weekRange.second).collect { summary ->
                _uiState.update { it.copy(weeklySalesTotal = summary.total) }
            }
        }

        val monthRange = DateUtils.getThisMonthRange()

        viewModelScope.launch {
            saleUseCase.getMonthlyProductsSold(monthRange.first, monthRange.second).collect { quantity ->
                _uiState.update { it.copy(monthlyProductsSold = quantity) }
            }
        }

        viewModelScope.launch {
            debtUseCase.getDebtorsCountWithPendingPayments().collect { count ->
                _uiState.update { it.copy(debtorsCount = count) }
            }
        }
        viewModelScope.launch {
            debtUseCase.getTopDebtors().collect { debtors ->
                _uiState.update { it.copy(topDebtors = debtors) }
            }
        }
    }

}
