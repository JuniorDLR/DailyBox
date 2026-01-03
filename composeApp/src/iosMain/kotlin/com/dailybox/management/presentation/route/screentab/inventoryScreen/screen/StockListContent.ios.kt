package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.AdjustStockRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedList
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens

import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map

@Composable
actual fun StockListContent(
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    mainViewModel: MainViewModel,
    stockListState: LazyListState
) {
    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()
    val stockUIState = inventoryUIState.stockUiState
    
    val uiState = stockUIState.uiState
    val items = stockUIState.items
    val isLoadingMore = stockUIState.isLoading

    LaunchedEffect(stockListState) {
        snapshotFlow { stockListState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val currentUiState = inventoryViewModel.inventoryUIState.value.stockUiState
                index != -1 && index >= currentUiState.items.size - 5 && !currentUiState.endReached && !currentUiState.isLoading
            }
            .collect {
                inventoryViewModel.loadNextStocks()
            }
    }

    when (uiState) {
        UiState.LOADING -> LoadingContent()
        UiState.EMPTY -> EmptyContent(
            designTokens = designTokens,
            title = "No hay stock registrados aun."
        )

        UiState.SUCCESS -> {
            SharedList(
                listState = stockListState,
                items = items,
                key = { it.product.idProduct },
                itemContent = { item ->
                    val name = "${item.product.name} ${item.product.measure}"
                    StockCard(
                        onAdjustStock = {
                            inventoryViewModel.enableUpdate(
                                isUpdate = true,
                                field = HandleProcessField.STOCK
                            )
                             mainViewModel.navigateTo(route = AdjustStockRoute(idStock = item.stock.first().idStock))
                        },
                        designTokens = designTokens,
                        name = name,
                        stockAvailable = item.stock.sumOf { it.quantityUnitPerBox }
                    )
                },
                footer = {
                    if (isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            )
        }

        UiState.ERROR -> ErrorContent(
            title = "Ocurrió un error al cargar los stocks.",
            designTokens = designTokens
        )
    }
}
