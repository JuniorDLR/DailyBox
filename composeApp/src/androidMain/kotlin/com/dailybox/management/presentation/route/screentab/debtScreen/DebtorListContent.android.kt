package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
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
import com.dailybox.management.domain.debt.model.DebtUI
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtUIState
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

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val maxWidth = maxWidth
        
        if (maxWidth < 600.dp) {
             LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                items(
                    count = debtorPagingItems.itemCount,
                    key = debtorPagingItems.itemKey { it.idDebt }
                ) { index ->
                    val item = debtorPagingItems[index]
                    if (item != null) {
                        DebtorItem(
                            item = item,
                            debtUIState = debtUIState,
                            mainViewModel = mainViewModel,
                            debtViewModel = debtViewModel,
                            designTokens = designTokens
                        )
                    }
                }

                when (val state = debtorPagingItems.loadState.refresh) {
                    is LoadState.Error -> {
                        item {
                           ErrorState(
                               message = state.error.message ?: "Error desconocido",
                               onRetry = { debtorPagingItems.retry() }
                           )
                        }
                    }
                    is LoadState.Loading -> {
                        item {
                            LoadingState()
                        }
                    }
                    else -> {
                        if (debtorPagingItems.itemCount == 0) {
                             item {
                                EmptyState(designTokens)
                            }
                        }
                    }
                }

                when (debtorPagingItems.loadState.append) {
                    is LoadState.Error -> {
                        item {
                            AppendError(onRetry = { debtorPagingItems.retry() })
                        }
                    }
                    is LoadState.Loading -> {
                        item {
                            AppendLoading()
                        }
                    }
                    else -> {}
                }
            }
        } else {
            // Tablet Grid
             LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
                horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
            ) {
                items(
                    count = debtorPagingItems.itemCount,
                    key = debtorPagingItems.itemKey { it.idDebt }
                ) { index ->
                    val item = debtorPagingItems[index]
                    if (item != null) {
                        DebtorItem(
                            item = item,
                            debtUIState = debtUIState,
                            mainViewModel = mainViewModel,
                            debtViewModel = debtViewModel,
                            designTokens = designTokens
                        )
                    }
                }

                when (val state = debtorPagingItems.loadState.refresh) {
                    is LoadState.Error -> {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                           ErrorState(
                               message = state.error.message ?: "Error desconocido",
                               onRetry = { debtorPagingItems.retry() }
                           )
                        }
                    }
                    is LoadState.Loading -> {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            LoadingState()
                        }
                    }
                    else -> {
                        if (debtorPagingItems.itemCount == 0) {
                             item(span = { GridItemSpan(maxLineSpan) }) {
                                EmptyState(designTokens)
                            }
                        }
                    }
                }

                when (debtorPagingItems.loadState.append) {
                    is LoadState.Error -> {
                         item(span = { GridItemSpan(maxLineSpan) }) {
                            AppendError(onRetry = { debtorPagingItems.retry() })
                        }
                    }
                    is LoadState.Loading -> {
                         item(span = { GridItemSpan(maxLineSpan) }) {
                            AppendLoading()
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}

@Composable
private fun DebtorItem(
    item: DebtUI,
    debtUIState: DebtUIState,
    mainViewModel: MainViewModel,
    debtViewModel: DebtViewModel,
    designTokens: DesignTokens
) {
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

@Composable
private fun ErrorState(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = message)
        TextButton(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun LoadingState() {
     Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun EmptyState(designTokens: DesignTokens) {
    SharedEmptyState(
        title = "No hay morosos registrados",
        designTokens = designTokens
    )
}

@Composable
private fun AppendError(onRetry: () -> Unit) {
     Row(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(text = "Error al cargar más")
        TextButton(onClick = onRetry) {
            Text("Reintentar")
        }
    }
}

@Composable
private fun AppendLoading() {
    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
