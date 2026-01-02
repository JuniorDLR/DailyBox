package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.lazy.LazyListState
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.drink
import org.jetbrains.compose.resources.painterResource
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontFamily
import com.dailybox.management.data.relations.ProductWithStock
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.AdjustStockRoute
import com.dailybox.management.presentation.route.model.UpdateProductRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabData
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.ActionButton
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedCard
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedCardHeader
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedInfo
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedList
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedTabRow
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.TabShared
import com.dailybox.management.presentation.route.shared.SharedSearchBar
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import dailybox.composeapp.generated.resources.ic_cart
import dailybox.composeapp.generated.resources.ic_warehouse


@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel,
    mainViewModel: MainViewModel,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
) {

    Box(modifier = modifier) {
        InventoryBody(
            inventoryViewModel = inventoryViewModel,
            windowSizeClass = windowSizeClass,
            mainViewModel = mainViewModel
        )
    }
}

@Composable
fun InventoryBody(
    windowSizeClass: WindowSizeClass,
    inventoryViewModel: InventoryViewModel,
    mainViewModel: MainViewModel,
) {


    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()
    val productListState = rememberLazyListState()
    val stockListState = rememberLazyListState()
    
    // Infinite Scroll for Products
    LaunchedEffect(productListState) {
        snapshotFlow { productListState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val uiState = inventoryUIState.productUIState
                index != -1 && index >= uiState.items.size - 5 && !uiState.endReached && !uiState.isLoading
            }
            .collect {
                inventoryViewModel.loadNextProducts()
            }
    }

    // Infinite Scroll for Stocks
    LaunchedEffect(stockListState) {
        snapshotFlow { stockListState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val uiState = inventoryUIState.stockUiState
                index != -1 && index >= uiState.items.size - 5 && !uiState.endReached && !uiState.isLoading
            }
            .collect {
                inventoryViewModel.loadNextStocks()
            }
    }

    var expandedProductName by remember { mutableStateOf<String?>(null) }

    val productUIState = inventoryUIState.productUIState
    val stockUIState = inventoryUIState.stockUiState

    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val selectedTab = inventoryUIState.tab



    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = designTokens.spacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
    ) {
        SharedSearchBar(
            placeholder = "Buscar por nombre...",
            query = inventoryUIState.searchByName,
            onQueryChange = { name -> inventoryViewModel.onFieldSearchChange(name) },
            designTokens = designTokens
        )

        SharedTabRow(
            selectedTabIndex = selectedTab.ordinal,
            designTokens = designTokens
        ) {
            TabShared(
                selected = selectedTab == TabField.PRODUCT,
                onClick = { inventoryViewModel.selectContentTab(TabField.PRODUCT) },
                text = "Productos",
                designTokens = designTokens
            )
            TabShared(
                selected = selectedTab == TabField.STOCK,
                onClick = { inventoryViewModel.selectContentTab(TabField.STOCK) },
                text = "Stocks",
                designTokens = designTokens
            )
        }

        when (selectedTab) {
            TabField.PRODUCT -> {
                ProductContent(
                    uiState = productUIState.uiState,
                    designTokens = designTokens,
                    items = productUIState.items,
                    isLoadingMore = productUIState.isLoading,
                    expandedProductName = expandedProductName,
                    onExpandChange = { expandedProductName = it },
                    inventoryViewModel = inventoryViewModel,
                    mainViewModel = mainViewModel,
                    productListState = productListState
                )
            }

            TabField.STOCK -> {
                StockContent(
                    uiState = stockUIState.uiState,
                    items = stockUIState.items,
                    isLoadingMore = stockUIState.isLoading,
                    designTokens = designTokens,
                    inventoryViewModel = inventoryViewModel,
                    mainViewModel = mainViewModel,
                    stockListState = stockListState
                )
            }
        }
    }
}

@Composable
private fun StockContent(
    designTokens: DesignTokens,
    items: List<ProductWithStock>,
    isLoadingMore: Boolean,
    uiState: UiState,
    mainViewModel: MainViewModel,
    inventoryViewModel: InventoryViewModel,
    stockListState: LazyListState
) {
    when (uiState) {
        UiState.LOADING -> LoadingContent()
        UiState.EMPTY -> EmptyContent(
            designTokens = designTokens,
            title = "No hay stock registrados aun."
        )

        UiState.SUCCESS -> {
            SuccessStockContent(
                items = items,
                isLoadingMore = isLoadingMore,
                mainViewModel = mainViewModel,
                inventoryViewModel = inventoryViewModel,
                designTokens = designTokens,
                stockListState = stockListState
            )
        }

        UiState.ERROR -> ErrorContent(
            title = "Ocurrió un error al cargar los stocks.",
            designTokens = designTokens
        )
    }

}

@Composable
fun SuccessStockContent(
    items: List<ProductWithStock>,
    isLoadingMore: Boolean,
    mainViewModel: MainViewModel,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    stockListState: LazyListState
) {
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


@Composable
private fun ProductContent(
    uiState: UiState,
    designTokens: DesignTokens,
    items: List<ProductWithUnits>,
    isLoadingMore: Boolean,
    expandedProductName: String?,
    onExpandChange: (String?) -> Unit,
    inventoryViewModel: InventoryViewModel,
    mainViewModel: MainViewModel,
    productListState: LazyListState
) {
    when (uiState) {
        UiState.LOADING -> LoadingContent()
        UiState.EMPTY -> EmptyContent(
            designTokens = designTokens,
            title = "No hay productos registrados aun."
        )

        UiState.SUCCESS -> SuccessProductContent(
            items = items,
            isLoadingMore = isLoadingMore,
            designTokens = designTokens,
            expandedProductName = expandedProductName,
            onExpandChange = onExpandChange,
            inventoryViewModel = inventoryViewModel,
            mainViewModel = mainViewModel,
            productListState = productListState
        )

        UiState.ERROR -> ErrorContent(
            title = "Ocurrió un error al cargar los productos.",
            designTokens = designTokens
        )
    }
}

@Composable
fun LoadingContent() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
fun EmptyContent(
    title: String,
    designTokens: DesignTokens
) {
    EmptyFilter(
        title = title,
        designTokens = designTokens
    )
}

@Composable
private fun SuccessProductContent(
    items: List<ProductWithUnits>,
    isLoadingMore: Boolean,
    designTokens: DesignTokens,
    expandedProductName: String?,
    onExpandChange: (String?) -> Unit,
    inventoryViewModel: InventoryViewModel,
    mainViewModel: MainViewModel,
    productListState: LazyListState
) {
    SharedList(
        listState = productListState,
        items = items,
        key = { it.product.idProduct },
        itemContent = { item ->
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

@Composable
fun ErrorContent(
    title: String,
    designTokens: DesignTokens
) {
    EmptyFilter(
        title = title,
        designTokens = designTokens
    )
}


@Composable
fun StockCard(
    name: String,
    stockAvailable: Int,
    onAdjustStock: () -> Unit,
    designTokens: DesignTokens
) {
    SharedCard(
        designTokens = designTokens,
        content = {
            SharedCardHeader(
                designTokens = designTokens
            ) {
                SharedImage(
                    background = Color(color = 0XFFdaeaff),
                    painter = painterResource(resource = Res.drawable.ic_warehouse),
                    tint = Color(color = 0XFF2562ea),
                    designTokens = designTokens
                )
                Spacer(modifier = Modifier.padding(horizontal = designTokens.spacing.horizontalSpacing))
                SharedInfo(
                    item = TabData.WithStock(
                        name = name,
                        stockAvailable = stockAvailable
                    ),
                    modifier = Modifier.weight(weight = 1f),
                    designTokens = designTokens
                )
                Row(
                    modifier = Modifier
                        .clickable(onClick = onAdjustStock)
                        .background(
                            color = splashBackground.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                        )
                        .border(
                            width = 1.dp,
                            color = splashBackground,
                            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                        )
                        .padding(all = designTokens.spacing.contentSpacing),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        modifier = Modifier.size(size = designTokens.components.iconItemSize),
                        painter = painterResource(resource = Res.drawable.ic_cart),
                        contentDescription = "Ajustar",
                        tint = splashBackground
                    )
                    Spacer(modifier = Modifier.width(width = 5.dp))
                    Text(
                        text = "Ajustar",
                        color = splashBackground,
                        fontSize = designTokens.typography.bodyFontSize,
                        fontWeight = FontWeight.Normal,
                        fontFamily = FontFamily.SansSerif,
                    )
                }
            }
        }
    )

}


@Composable
fun ProductCard(
    item: ProductWithUnits,
    inventoryViewModel: InventoryViewModel,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    designTokens: DesignTokens
) {

    val productNameAndVolume = "${item.product.name} ${item.product.measure}"

    val casePrice = item.units.find { it.unitType == "Cajilla" }
    val unitPrice = item.units.find { it.unitType == "Unidad" }

    SharedCard(
        isExpanded = isExpanded,
        content = {
            SharedCardHeader(
                designTokens = designTokens
            ) {
                SharedImage(
                    background = Color(color = 0xFFF8F9FA),
                    painter = painterResource(resource = Res.drawable.drink),
                    designTokens = designTokens
                )
                Spacer(modifier = Modifier.padding(horizontal = designTokens.spacing.horizontalSpacing))
                SharedInfo(
                    item = TabData.WithProduct(
                        productNameAndVolume = productNameAndVolume,
                        unitPrice = unitPrice?.sellingPrice.toString(),
                        casePrice = casePrice?.sellingPrice.toString(),
                        quantityPerCase = casePrice?.quantityUnits ?: 0
                    ), modifier = Modifier.weight(weight = 1f),
                    designTokens = designTokens
                )
                ExpandCollapseButton(
                    isExpanded = isExpanded,
                    onToggleExpanded = onToggleExpanded,
                    designTokens = designTokens
                )
            }
        },
        onDelete = onDelete,
        onEdit = onEdit,
        designTokens = designTokens,
    )

}

@Composable
fun ExpandCollapseButton(
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    designTokens: DesignTokens
) {
    Box(
        modifier = Modifier
            .size(size = designTokens.components.sizeBox)
            .background(
                color = Color(color = 0xFFE0E0E0),
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
            )
            .clickable { onToggleExpanded() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = if (isExpanded) "Contraer" else "Expandir",
            tint = Color.Gray,
            modifier = Modifier.size(size = designTokens.components.expandedIconSize)
        )
    }
}

@Composable
fun ProductCardActions(
    isExpanded: Boolean,
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    designTokens: DesignTokens
) {
    AnimatedVisibility(
        visible = isExpanded,
        enter = slideInVertically(
            initialOffsetY = { it },
            animationSpec = tween(durationMillis = 300)
        ) + fadeIn(animationSpec = tween(durationMillis = 300)),
        exit = slideOutVertically(
            targetOffsetY = { it },
            animationSpec = tween(durationMillis = 300)
        ) + fadeOut(animationSpec = tween(durationMillis = 300))
    ) {
        SeparatorLine()
        ActionButtons(
            onDelete = onDelete,
            onEdit = onEdit,
            designTokens = designTokens
        )
    }
}

@Composable
fun SeparatorLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = 1.dp)
            .background(Color.LightGray.copy(alpha = 0.3f))
    )
}

@Composable
fun ActionButtons(
    onDelete: () -> Unit,
    onEdit: () -> Unit,
    designTokens: DesignTokens
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = designTokens.spacing.screenPadding, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            text = "Editar",
            backgroundColor = splashBackground.copy(alpha = 0.8f),
            onClick = onEdit,
            designTokens = designTokens
        )
    }
}

@Composable
fun TypeDesign(type: String, price: String, designTokens: DesignTokens) {


    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "($type unidad):",
            color = Color.Gray,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
        )
        Text(
            text = " $${price}",
            color = splashBackground,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.Normal
        )

    }
}


