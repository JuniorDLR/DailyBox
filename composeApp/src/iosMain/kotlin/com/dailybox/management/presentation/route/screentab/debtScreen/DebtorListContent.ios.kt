package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.model.SelectedChipDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@Composable
actual fun DebtorListContent(
    debtViewModel: DebtViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    modifier: Modifier
) {
    val debtUIState by debtViewModel.debtUIState.collectAsState()
    val debtListState = rememberLazyListState()

    LaunchedEffect(debtListState) {
        snapshotFlow { debtListState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val uiState = debtUIState
                index != -1 && index >= uiState.debtorList.items.size - 5 && !uiState.debtorList.endReached && !uiState.debtorList.isLoading
            }
            .collect {
                debtViewModel.loadNextDebtors()
            }
    }

    LazyColumn(
        state = debtListState,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(
            items = debtUIState.debtorList.items,
            key = { it.idDebt }) { item ->
            when (debtUIState.selectedChipDebt) {
                SelectedChipDebt.CONTAINER_DEBT -> {
                    CardContainerDebtDesign(
                        item = item,
                        mainViewModel = mainViewModel,
                        debtViewModel = debtViewModel,
                        designTokens = designTokens
                    )
                }
                else -> {
                    CardDebtDesign(
                        item = item,
                        mainViewModel = mainViewModel,
                        debtViewModel = debtViewModel,
                        designTokens = designTokens
                    )
                }
            }
        }

        if (debtUIState.debtorList.isLoading) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
        }
    }
}
