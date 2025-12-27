package com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.presentation.route.screentab.dashboardScreen.model.DashboardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import com.dailybox.management.domain.debt.DebtUseCase
import com.dailybox.management.domain.sale.SaleUseCase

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
        val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
        
        val endOfDay = LocalDateTime(now.year, now.month, now.dayOfMonth, 23, 59, 59, 999_999_999)
        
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

        val today = now.date
        val daysFromMonday = today.dayOfWeek.ordinal

        val startOfWeekDate = today.minus(daysFromMonday, kotlinx.datetime.DateTimeUnit.DAY)
        val startOfWeek = LocalDateTime(startOfWeekDate, kotlinx.datetime.LocalTime(0, 0, 0))

        val endOfWeekDate = startOfWeekDate.plus(6, kotlinx.datetime.DateTimeUnit.DAY)
        val endOfWeek = LocalDateTime(endOfWeekDate, kotlinx.datetime.LocalTime(23, 59, 59, 999_999_999))

        viewModelScope.launch {
            saleUseCase.getWeeklySalesSummary(startOfWeek, endOfWeek).collect { summary ->
                _uiState.update { it.copy(weeklySalesTotal = summary.total) }
            }
        }
        
        val startOfMonth = LocalDateTime(now.year, now.month, 1, 0, 0, 0)
        
        viewModelScope.launch {
            saleUseCase.getMonthlyProductsSold(startOfMonth, endOfDay).collect { quantity ->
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
