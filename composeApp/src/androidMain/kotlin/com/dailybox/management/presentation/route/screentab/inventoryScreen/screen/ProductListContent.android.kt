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
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.ui.graphics.Color
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.UpdateProductRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
actual fun ProductListContent(
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    mainViewModel: MainViewModel,
    expandedProductName: String?,
    onExpandChange: (String?) -> Unit,
    productListState: LazyListState
) {
    val lazyPagingItems = inventoryViewModel.productPagingFlow.collectAsLazyPagingItems()

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidth = maxWidth

        if (maxWidth < 600.dp) {
             LazyColumn(
                modifier = Modifier.fillMaxSize(),
                state = productListState,
                verticalArrangement = Arrangement.spacedBy(space = 16.dp)
            ) {

                if (lazyPagingItems.loadState.refresh is LoadState.Loading) {
                    item {
                       LoadingContent()
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.Error) {
                     item {
                        ErrorContent(title = "Ocurrió un error al cargar los productos.", designTokens = designTokens)
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.NotLoading && lazyPagingItems.itemCount == 0) {
                     item {
                        EmptyContent(title = "No hay productos registrados aun.", designTokens = designTokens)
                    }
                } else {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { it.product.idProduct }
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            val name = "${item.product.name}${item.product.measure}"
                            ProductCard(
                                designTokens = designTokens,
                                item = item,
                                inventoryViewModel = inventoryViewModel,
                                isExpanded = name == expandedProductName,
                                onDelete = {},
                                onEdit = {
                                    inventoryViewModel.enableUpdate(isUpdate = true, field = HandleProcessField.PRODUCT)
                                    mainViewModel.navigateTo(route = UpdateProductRoute(idProduct = item.product.idProduct))
                                },
                                onToggleExpanded = {
                                    onExpandChange(if (expandedProductName == name) null else name)
                                }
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
                        ErrorContent(title = "Ocurrió un error al cargar los productos.", designTokens = designTokens)
                    }
                } else if (lazyPagingItems.loadState.refresh is LoadState.NotLoading && lazyPagingItems.itemCount == 0) {
                     item(span = { GridItemSpan(maxLineSpan) }) {
                        EmptyContent(title = "No hay productos registrados aun.", designTokens = designTokens)
                    }
                } else {
                    items(
                        count = lazyPagingItems.itemCount,
                         key = lazyPagingItems.itemKey { it.product.idProduct }
                    ) { index ->
                        val item = lazyPagingItems[index]
                        if (item != null) {
                            val name = "${item.product.name}${item.product.measure}"
                            ProductCard(
                                designTokens = designTokens,
                                item = item,
                                inventoryViewModel = inventoryViewModel,
                                isExpanded = name == expandedProductName,
                                onDelete = {},
                                onEdit = {
                                    inventoryViewModel.enableUpdate(isUpdate = true, field = HandleProcessField.PRODUCT)
                                    mainViewModel.navigateTo(route = UpdateProductRoute(idProduct = item.product.idProduct))
                                },
                                onToggleExpanded = {
                                    onExpandChange(if (expandedProductName == name) null else name)
                                }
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
