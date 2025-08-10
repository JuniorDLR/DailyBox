package com.dailybox.management.ui.route.viewmodel

import androidx.lifecycle.ViewModel
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.model.MainUIState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update


class MainViewModel() : ViewModel() {


    private val _mainViewModel = MutableStateFlow(value = MainUIState())
    val mainViewModel: StateFlow<MainUIState> = _mainViewModel.asStateFlow()


    fun onTabSelected(tab: MainTab) {
        _mainViewModel.update { it.copy(selectedTab = tab) }
    }

}