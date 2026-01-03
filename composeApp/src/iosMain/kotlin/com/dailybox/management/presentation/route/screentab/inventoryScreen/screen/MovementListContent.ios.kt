package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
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
    val listState = rememberLazyListState()

    LaunchedEffect(listState) {
        snapshotFlow { listState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val uiState = inventoryUIState.movementUiState
                index != -1 && index >= uiState.items.size - 5 && !uiState.endReached && !uiState.isLoading
            }
            .collect {
                inventoryViewModel.loadNextMovements()
            }
    }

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

            val movementState = inventoryUIState.movementUiState
            when (movementState.uiState) {
                UiState.LOADING -> {
                    item { LoadingContent() }
                }

                UiState.EMPTY -> {
                    item {
                        EmptyContent(
                            designTokens = designTokens,
                            title = "No hay movimientos registrados aún."
                        )
                    }
                }

                UiState.ERROR -> {
                    item {
                        ErrorContent(
                            title = "Ocurrió un error al cargar los movimientos.",
                            designTokens = designTokens
                        )
                    }
                }

                UiState.SUCCESS -> {
                    items(
                        items = movementState.items,
                        key = { it.id }
                    ) { model ->
                        MovementCard(
                            designTokens = designTokens,
                            model = model
                        )
                    }
                    
                    if (movementState.isLoading) {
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
        },
        onBackClick = onBackClick,
        designTokens = designTokens
    )
}
