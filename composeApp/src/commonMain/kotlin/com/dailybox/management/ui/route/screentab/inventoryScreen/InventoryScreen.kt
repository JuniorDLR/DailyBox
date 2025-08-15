package com.dailybox.management.ui.route.screentab.inventoryScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.screentab.InputTextProfile
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductError
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductField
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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ShowDialog
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.StockUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabData
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabField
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
    val selectedTab = productUIState.uiDialogState.tab
    val showDialog = productUIState.uiDialogState.dialog



    when (showDialog) {
        ShowDialog.None -> {}
        ShowDialog.ProductDialog -> {
            DialogProductDesign(
                inventoryViewModel = inventoryViewModel,
                productUIState = productUIState,
                onDismissRequest = {
                    inventoryViewModel.showAddDialogPI(showDialog = ShowDialog.None)
                })
        }

        ShowDialog.StockDialog -> {}
    }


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
        ProductsSearchBar(query = query, onQueryChange = { query = it })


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
                            onClick = {

                            }
                        )
                    }
                )

            }
        }

    }
}


@Composable
fun TabShared(
    selected: Boolean,
    onClick: () -> Unit,
    text: String
) {

    Tab(
        modifier = Modifier
            .height(height = 35.dp)
            .background(
                color = if (selected) splashBackground else Color.White,
                shape = RoundedCornerShape(size = 10.dp)
            ),
        selected = selected,
        onClick = onClick,
        text = { Text(text = text) },
        selectedContentColor = Color.White,
        unselectedContentColor = Color.Black
    )

}

@Composable
fun ProductsSearchBar(
    query: String,
    onQueryChange: (String) -> Unit
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(size = 12.dp)),
        placeholder = {
            Text(
                text = "Buscar por nombre...",
                color = Color.Gray
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Buscar",
                tint = Color.Gray,
                modifier = Modifier.size(size = 24.dp)
            )
        },
        trailingIcon = {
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
        singleLine = true
    )
}

@Composable
fun <T> SharedList(
    items: List<T>,
    key: (item: T) -> Any,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: T) -> Unit

) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        items(
            items = items,
            key = key
        ) { item ->
            itemContent(item)

        }
    }
}

@Composable
fun SharedCard(
    modifier: Modifier,
    isExpanded: Boolean? = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        shape = RoundedCornerShape(size = 12.dp),
        content = {
            Column {
                content()
                ProductCardActions(
                    isExpanded = isExpanded == true
                )
            }
        }
    )
}


@Composable
fun StockCard(
    onClick: () -> Unit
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
                    onClick = onClick,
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
    onToggleExpanded: () -> Unit
) {
    SharedCard(
        modifier = Modifier.fillMaxWidth(),
        isExpanded = isExpanded,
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
fun SharedCardHeader(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically, content = content
    )
}

@Composable
fun SharedImage(
    size: Dp,
    background: Color,
    painter: Painter,
    tint: Color? = null

) {
    Box(
        modifier = Modifier
            .size(size = size)
            .background(
                color = background,
                shape = RoundedCornerShape(size = 10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painter,
            contentDescription = "Icono",
            modifier = Modifier.size(size = 35.dp),
            colorFilter = tint?.let { ColorFilter.tint(it) }
        )

    }
}

@Composable
fun SharedInfo(
    item: TabData,
    modifier: Modifier
) {
    Column(
        modifier = modifier
    ) {
        when (item) {
            is TabData.WithProduct -> {
                Text(
                    text = item.productName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = item.volume,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W600,
                    color = Color.Gray
                )
                TypeDesign(
                    type = "1",
                    price = "1.50"
                )
                TypeDesign(
                    type = "12",
                    price = "15.00"
                )
            }

            is TabData.WithStock -> {
                Text(text = item.name, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(text = "Stock: ${item.stockAvailable} disponibles", color = Color.Gray)
            }
        }
    }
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
    isExpanded: Boolean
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
        ActionButtons()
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
fun ActionButtons() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceEvenly
    ) {
        ActionButton(
            text = "Editar",
            backgroundColor = splashBackground.copy(alpha = 0.8f),
            onClick = {

            }
        )
        ActionButton(
            text = "Eliminar",
            backgroundColor = inputIconErrorColor.copy(alpha = 0.8f),
            onClick = {

            }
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
    productUIState: ProductUIState,
    onDismissRequest: () -> Unit,
    inventoryViewModel: InventoryViewModel
) {
    val isLoading = productUIState.productError == ProductError.Loading

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = true
        ),
        content = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .safeContentPadding()
                    .background(color = Color.White, shape = RoundedCornerShape(size = 16.dp))
                    .padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Agregar Producto",
                            fontSize = 20.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )

                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = Color.Gray,
                            modifier = Modifier.size(size = 25.dp).clickable {
                                inventoryViewModel.setFieldNull()
                                onDismissRequest()
                            }
                        )
                    }
                }
                item {
                    InputTextProfile(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.productName,
                        text = "Nombre del Producto",
                        isLoading = isLoading,
                        placeholder = "Eje: Coca cola ",
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueChange(
                                field = ProductField.PRODUCT_NAME,
                                value = newValue
                            )
                        },
                        warningError = productUIState.productNameError
                    )
                }
                item {
                    InputTextProfile(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.volume,
                        isLoading = isLoading,
                        text = "Medida (ej: 250ml, 1L)",
                        placeholder = "Eje:1L",
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueChange(
                                field = ProductField.VOLUME,
                                value = newValue
                            )
                        },
                        warningError = productUIState.volumeError
                    )
                }
                item {
                    InputTextProfile(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.amountOfCase,
                        isLoading = isLoading,
                        text = "Cantidad de Unidades por Cajilla",
                        placeholder = "Eje: 12",
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueChange(
                                field = ProductField.AMOUNT_OF_CASE,
                                value = newValue
                            )
                        },
                        warningError = productUIState.amountOfCaseError
                    )
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
                    ) {
                        InputTextProfile(
                            modifier = Modifier.weight(weight = 1f),
                            value = productUIState.unitPrice,
                            text = "Precio por unidad ($)",
                            isLoading = isLoading,
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { newValue ->
                                inventoryViewModel.onFieldValueChange(
                                    field = ProductField.UNIT_PRICE,
                                    value = newValue
                                )
                            },
                            warningError = productUIState.unitPriceError
                        )
                        InputTextProfile(
                            modifier = Modifier.weight(weight = 1f),
                            value = productUIState.casePrice,
                            text = "Precio por cajilla ($)",
                            isLoading = isLoading,
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { newValue ->
                                inventoryViewModel.onFieldValueChange(
                                    field = ProductField.CASE_PRICE,
                                    value = newValue
                                )
                            },
                            warningError = productUIState.casePriceError
                        )
                    }
                }
                item {
                    ButtonSharedLS(
                        buttonText = "Guardar Producto",
                        onClicked = {
                            inventoryViewModel.savedProduct {
                                onDismissRequest()
                            }
                        },
                        isLoading = productUIState.productError == ProductError.Loading
                    )
                }


            }

        }
    )

}


@Composable
fun ActionButton(
    text: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(width = 1.dp, color = Color.Transparent),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(size = 8.dp),
    ) {
        Text(text = text)

    }
}

