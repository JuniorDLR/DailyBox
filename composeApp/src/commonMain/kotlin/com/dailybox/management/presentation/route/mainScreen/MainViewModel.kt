package com.dailybox.management.presentation.route.mainScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailybox.management.presentation.route.model.MainTab
import com.dailybox.management.presentation.route.model.MainUIState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch


class MainViewModel() : ViewModel() {


    private val _mainViewModel = MutableStateFlow(value = MainUIState())
    val mainViewModel: StateFlow<MainUIState> = _mainViewModel.asStateFlow()
    private val _navigationEvents = MutableSharedFlow<String>()
    val navigationEvents: SharedFlow<String> = _navigationEvents.asSharedFlow()

    private val _visibleDialog = MutableStateFlow<ScreenAction?>(null)
    val visibleDialog: StateFlow<ScreenAction?> = _visibleDialog.asStateFlow()



    fun showDialogShared(option: ScreenAction) {
        _visibleDialog.value = option
    }

    fun dismissDialog() {
        _visibleDialog.value = null
    }

    fun onTabSelected(tab: MainTab) {
        _mainViewModel.update { it.copy(selectedTab = tab) }
    }

    fun navigateTo(route: String) {
        viewModelScope.launch {
            _navigationEvents.emit(value = route)
        }
    }




}