package com.dailybox.management.ui.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledInventory
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.TextFieldData
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.backgroundIconDate
import com.dailybox.management.ui.theme.backgroundIconStock
import com.dailybox.management.ui.theme.textColorDate
import com.dailybox.management.ui.theme.textColorUnit
import com.dailybox.management.ui.theme.tintIconDate
import com.dailybox.management.ui.theme.tintIconStock
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.calendar
import dailybox.composeapp.generated.resources.ic_cart
import dailybox.composeapp.generated.resources.stacked
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun AddStockScreen(
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AddStockBody(
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick
        )
    }
}

@Composable
fun AddStockBody(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel
) {

    HandledInventory(
        title = "Agregar Stock",
        onBackClick = onBackClick,
        content = {
            item {
                SearchCustomStock()
            }
            item {
                SectionStockAndMovements()
            }
            item {
                MovementType()
            }
            item {
                SectionAmountCase()
            }
            item {
                TotalPrice()
            }
            item {
                SectionButton()
            }
        }
    )
}

@Composable
fun SectionButton() {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        ButtonSharedLS(
            modifier = Modifier.weight(weight = 1f),
            buttonText = "Cancelar",
            onClicked = {},
            isLoading = false
        )
        ButtonSharedLS(
            modifier = Modifier.weight(weight = 1f),
            buttonText = "Guardad",
            onClicked = {},
            isLoading = false
        )
    }
}

@Composable
fun TotalPrice() {
    CustomOutlinedTextField(
        textFieldData = TextFieldData(
            modifier = Modifier.fillMaxWidth(),
            value = "",
            text = "Precio compra total ($)",
            placeholder = "0.00",
            onValueChange = {},
            isLoading = false,
            warningError = null
        )
    )
}

@Composable
fun SectionAmountCase() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Cantidad comprada",
                placeholder = "Ej: 5",
                onValueChange = {},
                isLoading = false,
                warningError = null
            )
        )
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Unidad comprada",
                placeholder = "Cajilla",
                onValueChange = {},
                isLoading = true,
                warningError = null
            )
        )

    }
}

@Composable
fun SectionStockAndMovements() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(size = 16.dp))
            .padding(all = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionSM(
                painter = painterResource(resource = Res.drawable.stacked),
                textColor = textColorUnit,
                iconTint = tintIconStock,
                backgroundIcon = backgroundIconStock,
                title = "Stock Disponible",
                description = "0",
                lastItem = "Unidades",
            )
            SectionSM(
                painter = painterResource(resource = Res.drawable.calendar),
                textColor = textColorDate,
                iconTint = tintIconDate,
                backgroundIcon = backgroundIconDate,
                title = "Fecha de movimiento",
                description = "16/08/2025",
                lastItem = "Hoy",
            )


        }
    }
}

@Composable
fun MovementType() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = backgroundIconDate, shape = RoundedCornerShape(size = 16.dp))
            .border(width = 1.dp, color = textColorDate, shape = RoundedCornerShape(size = 16.dp))
            .padding(all = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 8.dp)
        ) {
            Icon(
                painter = painterResource(resource = Res.drawable.ic_cart),
                contentDescription = "Compra",
                tint = textColorDate,
                modifier = Modifier.size(size = 20.dp)
            )
            Text(text = "Tipo: ", fontWeight = FontWeight.SemiBold, color = textColorDate)
            Text(
                text = "Compra a Proveedor.",
                fontWeight = FontWeight.SemiBold,
                color = textColorDate
            )

        }

    }
}

@Composable
fun SectionSM(
    title: String,
    description: String,
    lastItem: String,
    painter: Painter,
    textColor: Color,
    iconTint: Color,
    backgroundIcon: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = appBackgroundColor, shape = RoundedCornerShape(size = 16.dp))
            .border(
                width = 1.dp,
                color = Color.Gray.copy(alpha = 0.4f),
                shape = RoundedCornerShape(size = 16.dp)
            )
            .padding(all = 10.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(color = backgroundIcon, shape = RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painter,
                    contentDescription = "Stock",
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = 5.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(text = title, color = Color.Gray)
                Text(text = description, color = Color.Black, fontWeight = FontWeight.SemiBold)

            }

            Box(
                modifier = Modifier
                    .background(color = backgroundIcon, shape = RoundedCornerShape(size = 10.dp))
                    .padding(all = 8.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                Text(text = lastItem, color = textColor, fontWeight = FontWeight.SemiBold)

            }


        }

    }

}

@Composable
fun SearchCustomStock() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = "Producto")
        ProductsSearchBar(
            query = "",
            placeholder = "Buscar producto...",
            isSearchStock = true,
            onQueryChange = {

            }
        )

    }

}

