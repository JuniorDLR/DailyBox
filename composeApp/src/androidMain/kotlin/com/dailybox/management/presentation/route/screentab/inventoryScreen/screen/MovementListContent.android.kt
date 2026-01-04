package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.bottomNavBackground

@OptIn(ExperimentalMaterial3Api::class)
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
    
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidth = maxWidth

        if (maxWidth < 600.dp) {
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
        } else {
            // Tablet/Desktop Grid Layout
             val gridState = rememberLazyGridState()

             Scaffold(
                modifier = Modifier.fillMaxSize(),
                topBar = {
                    TopAppBar(
                        modifier = Modifier.fillMaxWidth(),
                        title = {
                            Text(
                                text = "Movimientos de Inventario",
                                fontSize = designTokens.components.topAppBarTitleSize,
                                fontWeight = FontWeight.Medium,
                                fontFamily = FontFamily.SansSerif,
                                color = Color.Black,
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = onBackClick) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Retroceder"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = bottomNavBackground,
                            scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                            titleContentColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                },
                containerColor = appBackgroundColor
            ) { paddingValues ->
                 LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 340.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(paddingValues)
                        .padding(all = designTokens.spacing.screenPadding),
                    state = gridState,
                    verticalArrangement = Arrangement.spacedBy(16.dp), // spacedBy(designTokens.spacing.verticalItemSpacing) but tokens not accessible as DP directly? 16.dp is safe
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Header full width
                    item(span = { GridItemSpan(maxLineSpan) }) {
                         RecordMovement(
                            filteredProducts = filteredProducts,
                            filteredCount = filteredCount,
                            designTokens = designTokens,
                            inventoryUIState = inventoryUIState,
                            inventoryViewModel = inventoryViewModel
                        )
                    }

                    if (lazyPagingItems.loadState.refresh is LoadState.Loading) {
                        item(span = { GridItemSpan(maxLineSpan) }) { LoadingContent() }
                    } else if (lazyPagingItems.loadState.refresh is LoadState.Error) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ErrorContent(
                                title = "Ocurrió un error al cargar los movimientos.",
                                designTokens = designTokens
                            )
                        }
                    } else {
                        if (lazyPagingItems.itemCount == 0 && lazyPagingItems.loadState.append is LoadState.NotLoading) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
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
                                item(span = { GridItemSpan(maxLineSpan) }) {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(16.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                                    }
                                }
                            }

                            if (lazyPagingItems.loadState.append is LoadState.Error) {
                                item(span = { GridItemSpan(maxLineSpan) }) {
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
                }
            }
        }
    }
}
