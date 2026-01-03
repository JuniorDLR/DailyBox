package com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.expense.ExpenseUseCase
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportUIState
import com.dailybox.management.presentation.route.screentab.reportScreen.model.SelectedChipReport
import com.dailybox.management.presentation.route.screentab.reportScreen.model.*
import com.dailybox.management.util.DateUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.datetime.*
import androidx.paging.cachedIn
import com.dailybox.management.util.DefaultPaginator
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.CoroutineScope

class ReportViewModel(
    private val saleUseCase: SaleUseCase,
    private val expenseUseCase: ExpenseUseCase
) : ViewModel() {

    private val _reportUIState = MutableStateFlow(value = ReportUIState())
    val reportUIState: StateFlow<ReportUIState> = _reportUIState.asStateFlow()

    private var dataJob: Job? = null

    @OptIn(ExperimentalCoroutinesApi::class)
    val productPagingFlow = reportUIState.map { it.selectedChipReport }
        .distinctUntilChanged()
        .flatMapLatest { chip ->
            val (start, end) = getDateRange(chip)
            saleUseCase.getProductReportsPager(start, end).flow
                .cachedIn(viewModelScope)
        }

    @OptIn(ExperimentalCoroutinesApi::class)
    val expensePagingFlow = reportUIState.map { it.selectedChipReport }
        .distinctUntilChanged()
        .flatMapLatest { chip ->
            val (start, end) = getDateRange(chip)
            expenseUseCase.getExpensesPager(start, end).flow
                .cachedIn(viewModelScope)
        }

    private val productPaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _reportUIState.update { it.copy(productPagingItems = it.productPagingItems.copy(isLoading = isLoading)) }
        },
        onRequest = { nextOffset ->
            try {
                val (start, end) = getDateRange(reportUIState.value.selectedChipReport)
                Result.success(saleUseCase.getProductReportsManualPaged(start, end, 20, nextOffset))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { items ->
            reportUIState.value.productPagingItems.items.size + items.size
        },
        onError = { throwable ->
            _reportUIState.update { it.copy(isLoading = false) }
        },
        onSuccess = { items, nextKey ->
            _reportUIState.update { state ->
                state.copy(
                    productPagingItems = state.productPagingItems.copy(
                        items = state.productPagingItems.items + items,
                        endReached = items.size < 20
                    )
                )
            }
        }
    )

    private val expensePaginator = DefaultPaginator(
        initialKey = 0,
        onLoadUpdated = { isLoading ->
            _reportUIState.update { it.copy(expensePagingItems = it.expensePagingItems.copy(isLoading = isLoading)) }
        },
        onRequest = { nextOffset ->
            try {
                val (start, end) = getDateRange(reportUIState.value.selectedChipReport)
                Result.success(expenseUseCase.getExpensesManualPaged(start, end, 20, nextOffset))
            } catch (e: Exception) {
                Result.failure(e)
            }
        },
        getNextKey = { items ->
            reportUIState.value.expensePagingItems.items.size + items.size
        },
        onError = { throwable ->
            _reportUIState.update { it.copy(isLoading = false) }
        },
        onSuccess = { items, nextKey ->
            _reportUIState.update { state ->
                state.copy(
                    expensePagingItems = state.expensePagingItems.copy(
                        items = state.expensePagingItems.items + items,
                        endReached = items.size < 20
                    )
                )
            }
        }
    )

    init {
        selectChipReport(SelectedChipReport.TODAY)
    }

    fun selectChipReport(chip: SelectedChipReport) {
        _reportUIState.update { it.copy(selectedChipReport = chip, isLoading = true) }
        loadReportData(chip)
        resetProductPagination()
        resetExpensePagination()
    }

    fun loadNextProducts(scope: CoroutineScope = viewModelScope) {
        val state = reportUIState.value.productPagingItems
        if (state.isLoading || state.endReached) return
        scope.launch { productPaginator.loadNextItems() }
    }

    fun loadNextExpenses(scope: CoroutineScope = viewModelScope) {
        val state = reportUIState.value.expensePagingItems
        if (state.isLoading || state.endReached) return
        scope.launch { expensePaginator.loadNextItems() }
    }

    private fun resetProductPagination() {
        _reportUIState.update { it.copy(productPagingItems = PaginatedItems()) }
        productPaginator.reset()
        loadNextProducts()
    }

    private fun resetExpensePagination() {
        _reportUIState.update { it.copy(expensePagingItems = PaginatedItems()) }
        expensePaginator.reset()
        loadNextExpenses()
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