package com.dailybox.management.presentation.route.mainScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.domain.sale.SaleUseCase
import com.dailybox.management.domain.user.usecase.CheckUserSessionUseCase
import com.dailybox.management.domain.user.usecase.LogoutUseCase
import com.dailybox.management.domain.user.usecase.SessionState
import com.dailybox.management.presentation.route.model.MainTab
import com.dailybox.management.presentation.route.model.MainUIState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone.Companion.currentSystemDefault
import kotlinx.datetime.toLocalDateTime

class MainViewModel(
    checkUserSessionUseCase: CheckUserSessionUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val saleUseCase: SaleUseCase
) : ViewModel() {


    private val _mainViewModel = MutableStateFlow(value = MainUIState())
    val mainViewModel: StateFlow<MainUIState> = _mainViewModel.asStateFlow()
    private val _navigationEvents = MutableSharedFlow<Any>()
    val navigationEvents: SharedFlow<Any> = _navigationEvents.asSharedFlow()

    private val _visibleDialog = MutableStateFlow<ScreenAction?>(value = null)
    val visibleDialog: StateFlow<ScreenAction?> = _visibleDialog.asStateFlow()

    private val _topSellingProducts = MutableStateFlow<List<com.dailybox.management.presentation.route.screentab.dashboardScreen.SoldProduct>>(emptyList())
    val topSellingProducts: StateFlow<List<com.dailybox.management.presentation.route.screentab.dashboardScreen.SoldProduct>> = _topSellingProducts.asStateFlow()

    val sessionState: StateFlow<SessionState> = checkUserSessionUseCase.invoke().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(stopTimeoutMillis = 5000),
        initialValue = SessionState.LoggedLoading
    )

    fun showDialogShared(option: ScreenAction) {
        _visibleDialog.value = option
        if (option is DashBoardOption.TopSellingProducts) {
            getTopSellingProducts()
        }
    }

    private fun getTopSellingProducts() {
        viewModelScope.launch {

            val now = Clock.System.now().toLocalDateTime(currentSystemDefault())
            val startOfMonth = LocalDateTime(now.year, now.month, 1, 0, 0, 0)
            val endOfDay = LocalDateTime(now.year, now.month, now.day, 23, 59, 59)

            saleUseCase.getProductReports(fromDate = startOfMonth, toDate = endOfDay).collect { reports ->
                val topProducts = reports
                    .sortedByDescending { it.quantitySold }
                    .map { 
                        com.dailybox.management.presentation.route.screentab.dashboardScreen.SoldProduct(
                            name = it.productName,
                            sales = it.quantitySold
                        ) 
                    }
                _topSellingProducts.value = topProducts
            }
        }
    }

    fun dismissDialog() {
        _visibleDialog.value = null
    }

    fun onTabSelected(tab: MainTab) {
        _mainViewModel.update { it.copy(selectedTab = tab) }
    }


    fun navigateTo(route: Any) {
        viewModelScope.launch {
            _navigationEvents.emit(value = route)
        }
    }

    fun onLogOut() {
        viewModelScope.launch {
            logoutUseCase.invoke()
        }
    }
}