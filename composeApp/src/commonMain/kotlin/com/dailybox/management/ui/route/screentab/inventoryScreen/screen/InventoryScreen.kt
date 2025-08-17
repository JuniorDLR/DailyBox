package com.dailybox.management.ui.route.screentab.inventoryScreen.screen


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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.drink
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.TabRow
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.StockUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabData
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.ActionButton
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedCard
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedCardHeader
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedInfo
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedList
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.TabShared
import com.dailybox.management.ui.theme.inputIconErrorColor
import dailybox.composeapp.generated.resources.ic_cart
import dailybox.composeapp.generated.resources.ic_warehouse


@Composable
fun InventoryScreen(
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    widthSizeClass: WindowWidthSizeClass
) {
    Box(modifier = modifier) {
        ProductsBody(
            inventoryViewModel = inventoryViewModel,
            widthSizeClass = widthSizeClass
        )
    }
}

@Composable
fun ProductsBody(
    widthSizeClass: WindowWidthSizeClass,
    inventoryViewModel: InventoryViewModel
) {
    val productUIState by inventoryViewModel.productUIState.collectAsState()

    val selectedTab = productUIState.tab


    var query by rememberSaveable { mutableStateOf("") }
    var expandedProductName by remember { mutableStateOf<String?>(null) }


    val allProducts = remember {
        List(size = 100) {
            ProductUIState(
                productName = "Producto $it",
                volume = "${(it % 5) + 1}L",
                unitPrice = "$10.0",
                casePrice = "$14.5"
            )
        }
    }

    val allStock = remember {
        List(size = 100) {
            StockUIState(
                nameProduct = "Producto $it",
                stockAmount = 5
            )

        }
    }

    val filteredStock = remember(
        query,
        allStock
    ) {
        if (query.isEmpty()) {
            allStock
        } else {
            allStock.filter { product ->
                product.nameProduct.contains(query, ignoreCase = true)

            }
        }
    }

    val filteredProducts = remember(
        query,
        allProducts
    ) {
        if (query.isEmpty()) {
            allProducts
        } else {
            allProducts.filter { product ->
                product.productName.contains(query, ignoreCase = true) ||
                        product.volume.contains(query, ignoreCase = true)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp)
    ) {


        TabRow(
            selectedTabIndex = selectedTab.ordinal,
            modifier = Modifier
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(10.dp))
                .border(
                    width = 1.dp,
                    color = Color.Gray.copy(alpha = 0.4f),
                    shape = RoundedCornerShape(10.dp)
                )
                .padding(all = 5.dp),
            containerColor = Color.White,
            indicator = { tabPositions -> },
            divider = {}
        )
        {
            TabShared(
                selected = selectedTab == TabField.PRODUCT,
                onClick = { inventoryViewModel.selectContentTab(tabField = TabField.PRODUCT) },
                text = "Productos"
            )
            TabShared(
                selected = selectedTab == TabField.STOCK,
                onClick = { inventoryViewModel.selectContentTab(tabField = TabField.STOCK) },
                text = "Stocks"
            )
        }
        ProductsSearchBar(
            query = query,
            placeholder = "Buscar por nombre...",
            onQueryChange = { query = it })


        when (selectedTab) {
            TabField.PRODUCT -> {
                SharedList(
                    items = filteredProducts,
                    key = { it.productName },
                    itemContent = { product ->
                        ProductCard(
                            item = product,
                            inventoryViewModel = inventoryViewModel,
                            isExpanded = product.productName == expandedProductName,
                            onDelete = {},
                            onEdit = {},
                            onToggleExpanded = {
                                expandedProductName =
                                    if (expandedProductName == product.productName) {
                                        null
                                    } else {
                                        product.productName
                                    }

                            }
                        )

                    }
                )
            }

            TabField.STOCK -> {
                SharedList(
                    items = filteredStock,
                    key = { it.nameProduct },
                    itemContent = { stock ->
                        StockCard(
                            onAdjustStock = {

                            }
                        )
                    }
                )

            }
        }

    }
}


@Composable
fun ProductsSearchBar(
    placeholder: String,
    query: String,
    onQueryChange: (String) -> Unit,
    isSearchStock: Boolean = false
) {

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(size = 12.dp)),
        placeholder = {
            Text(
                text = placeholder,
                color = if (isSearchStock) Color.Black else Color.Gray
            )
        },
        leadingIcon = if (!isSearchStock) {
            {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    modifier = Modifier.size(24.dp)
                )
            }
        } else null,
        trailingIcon = {
            if (!isSearchStock) {
                if (query.isNotEmpty()) {
                    IconButton(
                        onClick = { onQueryChange("") }
                    ) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Limpiar búsqueda",
                            tint = Color.Gray,
                            modifier = Modifier.size(size = 20.dp)
                        )
                    }
                }
            } else {
                Icon(
                    imageVector = if (isFocused) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isFocused) "Contraer" else "Expandir",
                    tint = Color.Gray,
                    modifier = Modifier.size(24.dp)
                )
            }
        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedBorderColor = Color.Gray,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            cursorColor = Color.Black,
            focusedPlaceholderColor = Color.Gray,
            unfocusedPlaceholderColor = Color.Gray
        ),
        shape = RoundedCornerShape(size = 12.dp),
        singleLine = true,
        interactionSource = interactionSource
    )
}

@Composable
fun StockCard(
    onAdjustStock: () -> Unit
) {
    SharedCard(
        modifier = Modifier.fillMaxWidth(),
        content = {
            SharedCardHeader {
                SharedImage(
                    size = 60.dp,
                    background = Color(color = 0XFFdaeaff),
                    painter = painterResource(resource = Res.drawable.ic_warehouse),
                    tint = Color(color = 0XFF2562ea)
                )
                Spacer(modifier = Modifier.padding(horizontal = 12.dp))
                SharedInfo(
                    item = TabData.WithStock(
                        name = "Café Americano",
                        stockAvailable = 4
                    ),
                    modifier = Modifier.weight(weight = 1f)
                )


                Button(
                    onClick = onAdjustStock,
                    modifier = Modifier
                        .border(
                            width = 1.dp,
                            color = splashBackground,
                            shape = RoundedCornerShape(size = 8.dp)
                        ),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = splashBackground.copy(alpha = 0.1f),
                        contentColor = splashBackground
                    ),
                    shape = RoundedCornerShape(size = 8.dp),
                    contentPadding = PaddingValues(all = 12.dp)
                ) {

                    Icon(
                        modifier = Modifier.size(size = 20.dp),
                        painter = painterResource(resource = Res.drawable.ic_cart),
                        contentDescription = "Ajustar",
                        tint = splashBackground
                    )
                    Spacer(modifier = Modifier.width(width = 5.dp))
                    Text(
                        text = "Ajustar",
                        color = splashBackground,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

            }
        }
    )

}


@Composable
fun ProductCard(
    item: ProductUIState,
    inventoryViewModel: InventoryViewModel,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    SharedCard(
        modifier = Modifier.fillMaxWidth(),
        isExpanded = isExpanded,
        onEdit = onEdit,
        onDelete = onDelete,
        content = {
            SharedCardHeader(
                content = {
                    SharedImage(
                        size = 60.dp,
                        background = Color(color = 0xFFF8F9FA),
                        painter = painterResource(resource = Res.drawable.drink)
                    )
                    Spacer(modifier = Modifier.padding(horizontal = 12.dp))
                    SharedInfo(
                        item = TabData.WithProduct(
                            productName = item.productName,
                            volume = item.volume,
                            unitPrice = item.unitPrice,
                            casePrice = item.casePrice
                        ), modifier = Modifier.weight(weight = 1f)
                    )
                    ExpandCollapseButton(
                        isExpanded = isExpanded,
                        onToggleExpanded = onToggleExpanded
                    )
                }
            )
        })

}

@Composable
fun ExpandCollapseButton(
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(50.dp)
            .background(
                color = Color(0xFFE0E0E0),
                shape = RoundedCornerShape(25.dp)
            )
            .clickable { onToggleExpanded() },
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (isExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = if (isExpanded) "Contraer" else "Expandir",
            tint = Color.Gray,
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
fun ProductCardActions(
    isExpanded: Boolean,
    onDelete: () -> Unit,
    onEdit: () -> Unit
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
        ActionButtons(onDelete = onDelete, onEdit = onEdit)
    }
}

@Composable
fun SeparatorLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color.LightGray.copy(alpha = 0.3f))
    )
}

@Composable
fun ActionButtons(
    onDelete: () -> Unit,
    onEdit: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            text = "Editar",
            backgroundColor = splashBackground.copy(alpha = 0.8f),
            onClick = onEdit
        )
        ActionButton(
            text = "Eliminar",
            backgroundColor = inputIconErrorColor.copy(alpha = 0.8f),
            onClick = onDelete
        )
    }
}

@Composable
fun TypeDesign(type: String, price: String) {

    val fontSize = 14.sp
    val fontWeight = FontWeight.W600
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "($type unidad):",
            color = Color.Gray,
            fontSize = fontSize,
            fontWeight = fontWeight
        )
        Text(
            text = " $${price}",
            color = splashBackground,
            fontSize = fontSize,
            fontWeight = fontWeight
        )

    }
}


@Composable
fun DialogProductDesign(
    dynamicText: Pair<String, String>,
    productUIState: ProductUIState,
    onDismissRequest: () -> Unit,
    inventoryViewModel: InventoryViewModel
) {
}