package com.dailybox.management.ui.route.screentab.ProductScreen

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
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
import com.dailybox.management.ui.route.screentab.ProductScreen.model.ProductsData
import com.dailybox.management.ui.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.drink
import org.jetbrains.compose.resources.painterResource


@Composable
fun ProductsScreen(modifier: Modifier = Modifier, widthSizeClass: WindowWidthSizeClass) {
    Box(modifier = modifier) {
        ProductsBody(widthSizeClass = widthSizeClass)
    }
}

@Composable
fun ProductsBody(widthSizeClass: WindowWidthSizeClass) {

    var query by rememberSaveable { mutableStateOf("") }
    val allProducts = remember {
        List(size = 100) {
            ProductsData(
                id = it,
                title = "Producto $it",
                volume = "${(it % 5) + 1}L",
                unit = "$8.0",
                case = "$14.5"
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
                product.title.contains(query, ignoreCase = true) ||
                        product.volume.contains(query, ignoreCase = true) ||
                        product.unit.contains(query, ignoreCase = true)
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
fun ProductsList(products: List<ProductsData>) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        items(
            items = products,
            key = { it.id }
        ) { product ->
            ProductCard(item = product)
        }
    }
}

@Composable
fun ProductCard(item: ProductsData) {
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
                    text = item.title,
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