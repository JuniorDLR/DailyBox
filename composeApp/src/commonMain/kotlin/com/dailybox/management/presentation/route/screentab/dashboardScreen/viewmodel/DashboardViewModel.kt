package com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel

import androidx.lifecycle.ViewModel
import com.dailybox.management.presentation.route.screentab.dashboardScreen.model.DashboardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class DashboardViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

}
