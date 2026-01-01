package com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.expense.ExpenseUseCase
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportUIState
import com.dailybox.management.presentation.route.screentab.reportScreen.model.SelectedChipReport
import com.dailybox.management.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.*

class ReportViewModel(
    private val saleUseCase: SaleUseCase,
    private val expenseUseCase: ExpenseUseCase
) : ViewModel() {

    private val _reportUIState = MutableStateFlow(value = ReportUIState())
    val reportUIState: StateFlow<ReportUIState> = _reportUIState.asStateFlow()

    private var dataJob: Job? = null

    init {
        selectChipReport(SelectedChipReport.TODAY)
    }

    fun selectChipReport(chip: SelectedChipReport) {
        _reportUIState.update { it.copy(selectedChipReport = chip, isLoading = true) }
        loadReportData(chip)
    }

    fun openFullReportUI(type: ReportType) {
        _reportUIState.update { it.copy(showFullReport = type) }
    }

    fun dismissFullReportUI() {
        _reportUIState.update { it.copy(showFullReport = null) }
    }

    private fun loadReportData(chip: SelectedChipReport) {
        dataJob?.cancel()
        dataJob = viewModelScope.launch {
            try {
                val (start, end) = getDateRange(chip)

                combine(
                    saleUseCase.getProductReports(start, end),
                    expenseUseCase.getExpensesByDateRange(start, end)
                ) { products, expenses ->
                val totalSales = products.sumOf { it.totalSales }
                val totalInvestment = products.sumOf { it.totalInvestment }
                val productProfit = products.sumOf { it.profit }
                val totalExpenses = expenses.sumOf { it.expenseAmount }

                // Net Profit = (Sales - Cost) - Expenses
                val netProfit = productProfit - totalExpenses

                Triple(products, expenses, Pair(totalSales, netProfit))
            }.collect { (products, expenses, stats) ->
                val (sales, profit) = stats
                _reportUIState.update {
                    it.copy(
                        productReports = products,
                        expenseReports = expenses,
                        totalSales = sales,
                        totalProfit = profit,
                        isLoading = false
                    )
                }
            }
        } catch (e: Exception) {
             e.printStackTrace()
             _reportUIState.update { it.copy(isLoading = false) }
        }
    }
    }

    private fun getDateRange(chip: SelectedChipReport): Pair<LocalDateTime, LocalDateTime> {
        return when (chip) {
            SelectedChipReport.TODAY -> DateUtils.getTodayRange()
            SelectedChipReport.THIS_WEEK -> DateUtils.getThisWeekRange()
            SelectedChipReport.THIS_MONTH -> DateUtils.getThisMonthRange()
            SelectedChipReport.ALL -> {
                val start = LocalDateTime(2000, 1, 1, 0, 0, 0)
                val end = LocalDateTime(2100, 12, 31, 23, 59, 0)
                start to end
            }
        }
    }
}