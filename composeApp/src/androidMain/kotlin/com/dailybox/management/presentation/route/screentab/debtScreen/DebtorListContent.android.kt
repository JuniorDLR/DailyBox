package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.model.SelectedChipDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.route.shared.SharedEmptyState

@Composable
actual fun DebtorListContent(
    debtViewModel: DebtViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    modifier: Modifier
) {
    val debtorPagingItems = debtViewModel.debtorPagingFlow.collectAsLazyPagingItems()
    val debtUIState by debtViewModel.debtUIState.collectAsState()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(
            count = debtorPagingItems.itemCount,
            key = debtorPagingItems.itemKey { it.idDebt }
        ) { index ->
            val item = debtorPagingItems[index]
            if (item != null) {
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
        }

        when (val state = debtorPagingItems.loadState.refresh) {
            is LoadState.Error -> {
                item {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = state.error.message ?: "Error desconocido")
                        TextButton(onClick = { debtorPagingItems.retry() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
            is LoadState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            else -> {
                if (debtorPagingItems.itemCount == 0) {
                     item {
                        SharedEmptyState(
                            title = "No hay morosos registrados",
                            designTokens = designTokens
                        )
                    }
                }
            }
        }

        when (debtorPagingItems.loadState.append) {
            is LoadState.Error -> {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(text = "Error al cargar más")
                        TextButton(onClick = { debtorPagingItems.retry() }) {
                            Text("Reintentar")
                        }
                    }
                }
            }
            is LoadState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            else -> {}
        }
    }
}
