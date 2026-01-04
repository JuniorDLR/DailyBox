package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.AdjustStockRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
actual fun StockListContent(
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    mainViewModel: MainViewModel,
    stockListState: LazyListState
) {
    val lazyPagingItems = inventoryViewModel.stockPagingFlow.collectAsLazyPagingItems()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val width = maxWidth

        if (width < 600.dp) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = stockListState,
                verticalArrangement = Arrangement.spacedBy(space = 16.dp)
            ) {
                if (lazyPagingItems.loadState.refresh is LoadState.Loading) {
                    item {
                        LoadingContent()
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.Error) {
                    item {
                        ErrorContent(title = "Ocurrió un error al cargar los stocks.", designTokens = designTokens)
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.NotLoading && lazyPagingItems.itemCount == 0) {
                    item {
                        EmptyContent(title = "No hay stock registrados aun.", designTokens = designTokens)
                    }
                } else {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { it.product.idProduct }
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            val name = "${item.product.name} ${item.product.measure}"
                            StockCard(
                                onAdjustStock = {
                                    inventoryViewModel.enableUpdate(
                                        isUpdate = true,
                                        field = HandleProcessField.STOCK
                                    )
                                    val stockId = item.stock.firstOrNull()?.idStock ?: 0
                                    mainViewModel.navigateTo(route = AdjustStockRoute(idStock = stockId))
                                },
                                designTokens = designTokens,
                                name = name,
                                stockAvailable = item.stock.sumOf { it.quantityUnitPerBox }
                            )
                        }
                    }

                    if (lazyPagingItems.loadState.append is LoadState.Loading) {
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
            }
        } else {
            val gridState = rememberLazyGridState()
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 340.dp),
                modifier = Modifier.fillMaxSize(),
                state = gridState,
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (lazyPagingItems.loadState.refresh is LoadState.Loading) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LoadingContent()
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.Error) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        ErrorContent(title = "Ocurrió un error al cargar los stocks.", designTokens = designTokens)
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.NotLoading && lazyPagingItems.itemCount == 0) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyContent(title = "No hay stock registrados aun.", designTokens = designTokens)
                    }
                } else {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { it.product.idProduct }
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            val name = "${item.product.name} ${item.product.measure}"
                            StockCard(
                                onAdjustStock = {
                                    inventoryViewModel.enableUpdate(
                                        isUpdate = true,
                                        field = HandleProcessField.STOCK
                                    )
                                    val stockId = item.stock.firstOrNull()?.idStock ?: 0
                                    mainViewModel.navigateTo(route = AdjustStockRoute(idStock = stockId))
                                },
                                designTokens = designTokens,
                                name = name,
                                stockAvailable = item.stock.sumOf { it.quantityUnitPerBox }
                            )
                        }
                    }

                    if (lazyPagingItems.loadState.append is LoadState.Loading) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
