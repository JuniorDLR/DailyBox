package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
actual fun MovementListContent(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass,
    inventoryUIState: InventoryUIState,
    filteredProducts: List<ProductWithUnits>,
    filteredCount: Int,
    designTokens: DesignTokens
) {
    val lazyPagingItems = inventoryViewModel.movementPagingFlow.collectAsLazyPagingItems()
    val listState = rememberLazyListState()

    HandledCustomScreen(
        title = "Movimientos de Inventario",
        listState = listState,
        content = {
            item {
                RecordMovement(
                    filteredProducts = filteredProducts,
                    filteredCount = filteredCount,
                    designTokens = designTokens,
                    inventoryUIState = inventoryUIState,
                    inventoryViewModel = inventoryViewModel
                )
            }

            if (lazyPagingItems.loadState.refresh is LoadState.Loading) {
                item { LoadingContent() }
            } else if (lazyPagingItems.loadState.refresh is LoadState.Error) {
                item {
                    ErrorContent(
                        title = "Ocurrió un error al cargar los movimientos.",
                        designTokens = designTokens
                    )
                }
            } else {
                if (lazyPagingItems.itemCount == 0 && lazyPagingItems.loadState.append is LoadState.NotLoading) {
                    item {
                        EmptyContent(
                            designTokens = designTokens,
                            title = "No hay movimientos registrados aún."
                        )
                    }
                } else {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { it.id }
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            MovementCard(
                                designTokens = designTokens,
                                model = item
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

                    if (lazyPagingItems.loadState.append is LoadState.Error) {
                        item {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Error al cargar más",
                                    color = Color.Red,
                                    fontSize = designTokens.typography.bodyFontSize
                                )
                                TextButton(onClick = { lazyPagingItems.retry() }) {
                                    Text(text = "Reintentar")
                                }
                            }
                        }
                    }
                }
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens
    )
}
