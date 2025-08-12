package com.dailybox.management.ui.route.viewmodel

import androidx.lifecycle.ViewModel
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.model.MainUIState
import com.dailybox.management.ui.route.screentab.ProductScreen.model.TabState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


class MainViewModel() : ViewModel() {


    private val _mainViewModel = MutableStateFlow(value = MainUIState())
    val mainViewModel: StateFlow<MainUIState> = _mainViewModel.asStateFlow()

    private val _tabState = MutableStateFlow(value = TabState.NONE)
    val tabState: StateFlow<TabState> = _tabState


    fun onTabSelected(tab: MainTab) {
        _mainViewModel.update { it.copy(selectedTab = tab) }
    }

    fun onTabAddSelected(addTabState: TabState) {
        _tabState.value = addTabState
    }

}