package com.dailybox.management.ui.route.screentab.productScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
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
    
    if (productUIState.showAddProductDialog) {
        DialogProductDesign(
            productViewModel = productViewModel,
            productUIState = productUIState,
            onDismissRequest = {
                productViewModel.showAddProductDialog(showDialog = false)
            })
    }
    var query by rememberSaveable { mutableStateOf("") }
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
        ProductsSearchBar(query = query, onQueryChange = { query = it })
        ProductsList(products = filteredProducts)
    }


}


@Composable
fun ProductsSearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(size = 12.dp)),
        placeholder = {
            Text(
                text = "Buscar productos...",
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
fun ProductsList(products: List<ProductUIState>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        items(
            items = products,
            key = { it.productName }
        ) { product ->
            ProductCard(item = product)
        }
    }
}

@Composable
fun ProductCard(item: ProductUIState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        ),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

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

            Spacer(modifier = Modifier.padding(horizontal = 12.dp))

            // Información del producto
            Column(
                modifier = Modifier.weight(1f)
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

