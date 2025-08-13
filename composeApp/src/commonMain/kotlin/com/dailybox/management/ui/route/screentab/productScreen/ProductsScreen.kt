package com.dailybox.management.ui.route.screentab.productScreen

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
import com.dailybox.management.ui.route.screentab.productScreen.model.ProductError
import com.dailybox.management.ui.route.screentab.productScreen.model.ProductField
import com.dailybox.management.ui.route.screentab.productScreen.model.ProductUIState
import com.dailybox.management.ui.route.screentab.productScreen.viewmodel.ProductViewModel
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
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.ui.graphics.vector.ImageVector
import com.dailybox.management.ui.route.screentab.productScreen.model.ShowDialog
import com.dailybox.management.ui.route.screentab.productScreen.model.TabField


@Composable
fun ProductsScreen(
    productViewModel: ProductViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    widthSizeClass: WindowWidthSizeClass
) {
    Box(modifier = modifier) {
        ProductsBody(
            productViewModel = productViewModel,
            widthSizeClass = widthSizeClass
        )
    }
}

@Composable
fun ProductsBody(
    widthSizeClass: WindowWidthSizeClass,
    productViewModel: ProductViewModel
) {
    val productUIState by productViewModel.productUIState.collectAsState()
    val selected = productUIState.uiDialogState.tab
    val showDialog = productUIState.uiDialogState.dialog



    when (showDialog) {
        ShowDialog.None -> {}
        ShowDialog.ProductDialog -> {
            DialogProductDesign(
                productViewModel = productViewModel,
                productUIState = productUIState,
                onDismissRequest = {
                    productViewModel.showAddDialogPI(showDialog = ShowDialog.None)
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
        TabRow(selectedTabIndex = productUIState.uiDialogState.tab.ordinal) {

            Tab(
                selected = selected == TabField.PRODUCT,
                onClick = { productViewModel.selectContentTab(tabField = TabField.PRODUCT) },
                text = { Text(text = "Productos") }
            )
            Tab(
                selected = selected == TabField.STOCK,
                onClick = { productViewModel.selectContentTab(tabField = TabField.STOCK) },
                text = { Text(text = "Inventario") })
        }

        when (selected) {
            TabField.PRODUCT -> {
                ProductsSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Buscar productos..."
                )
                ProductsList(
                    products = filteredProducts,
                    productViewModel = productViewModel,
                    expandedProductName = expandedProductName,
                    onToggleExpanded = { productName ->
                        expandedProductName = if (expandedProductName == productName) {
                            null
                        } else {
                            productName
                        }
                    }
                )
            }

            TabField.STOCK -> {
                ProductsSearchBar(
                    query = query,
                    onQueryChange = { query = it },
                    placeholder = "Buscar stock..."
                )
            }
        }

    }
}


@Composable
fun ProductsSearchBar(
    placeholder:String,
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
                text = placeholder,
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
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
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
fun ProductsList(
    products: List<ProductUIState>,
    productViewModel: ProductViewModel,
    expandedProductName: String?,
    onToggleExpanded: (String) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        items(
            items = products,
            key = { it.productName }
        ) { product ->
            ProductCard(
                item = product,
                productViewModel = productViewModel,
                isExpanded = product.productName == expandedProductName,
                onToggleExpanded = {
                    onToggleExpanded(product.productName)
                }
            )
        }
    }
}

@Composable
fun ProductCard(
    item: ProductUIState,
    productViewModel: ProductViewModel,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column {
            ProductCardHeader(
                item = item,
                isExpanded = isExpanded,
                onToggleExpanded = onToggleExpanded
            )

            ProductCardActions(
                isExpanded = isExpanded
            )
        }
    }
}

@Composable
fun ProductCardHeader(
    item: ProductUIState,
    isExpanded: Boolean,
    onToggleExpanded: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProductImage()

        Spacer(modifier = Modifier.padding(horizontal = 12.dp))

        ProductInfo(item = item, modifier = Modifier.weight(weight = 1f))

        ExpandCollapseButton(
            isExpanded = isExpanded,
            onToggleExpanded = onToggleExpanded
        )
    }
}

@Composable
fun ProductImage() {
    Box(
        modifier = Modifier
            .size(60.dp)
            .background(
                color = Color(0xFFF8F9FA),
                shape = RoundedCornerShape(10.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(resource = Res.drawable.drink),
            contentDescription = "Producto",
            modifier = Modifier.size(35.dp)
        )
    }
}

@Composable
fun ProductInfo(item: ProductUIState, modifier: Modifier) {
    Column(
        modifier = modifier
    ) {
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
        EditButton()
        DeleteButton()
    }
}

@Composable
fun EditButton() {
    ActionButton(
        icon = Icons.Default.Search, // Por ahora uso Search, pero debería ser un icono de editar
        text = "Editar",
        backgroundColor = Color(0xFFE8F5E8), // Verde claro
        iconTint = Color(0xFF2E7D32), // Verde oscuro
        textColor = Color(0xFF2E7D32),
        onClick = {
            // Aquí iría la lógica para editar
        }
    )
}

@Composable
fun DeleteButton() {
    ActionButton(
        icon = Icons.Default.Close,
        text = "Eliminar",
        backgroundColor = Color(0xFFFFEBEE), // Rojo claro
        iconTint = Color(0xFFD32F2F), // Rojo oscuro
        textColor = Color(0xFFD32F2F),
        onClick = {
            // Aquí iría la lógica para eliminar
        }
    )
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
    productViewModel: ProductViewModel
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
                                productViewModel.setFieldNull()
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
                            productViewModel.onFieldValueChange(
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
                            productViewModel.onFieldValueChange(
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
                            productViewModel.onFieldValueChange(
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
                                productViewModel.onFieldValueChange(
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
                                productViewModel.onFieldValueChange(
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
                            productViewModel.savedProduct {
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
    icon: ImageVector,
    text: String,
    backgroundColor: Color,
    iconTint: Color,
    textColor: Color,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .background(
                    color = backgroundColor,
                    shape = RoundedCornerShape(28.dp)
                )
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                tint = iconTint,
                modifier = Modifier.size(24.dp)
            )
        }
        Spacer(modifier = Modifier.padding(vertical = 4.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            color = textColor,
            fontWeight = FontWeight.Medium
        )
    }
}

