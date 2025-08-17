package com.dailybox.management.ui.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.dailybox.management.ui.theme.backgroundDateContainer
import com.dailybox.management.ui.theme.backgroundIconDate
import com.dailybox.management.ui.theme.backgroundIconStock
import com.dailybox.management.ui.theme.backgroundIconType
import com.dailybox.management.ui.theme.backgroundStockContainer
import com.dailybox.management.ui.theme.backgroundTypeContainer
import com.dailybox.management.ui.theme.borderDateContainer
import com.dailybox.management.ui.theme.borderStockContainer
import com.dailybox.management.ui.theme.borderTypeContainer
import com.dailybox.management.ui.theme.iconDate
import com.dailybox.management.ui.theme.iconStock
import com.dailybox.management.ui.theme.iconType
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.textDateAccent
import com.dailybox.management.ui.theme.textStockAccent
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
            item { CardStockDesign() }
        }
    )
}

@Composable
fun CardStockDesign() {

    val roundedCornerShape = RoundedCornerShape(size = 16.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White, shape = roundedCornerShape)
            .border(width = 1.dp, color = Color.Transparent, shape = roundedCornerShape),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 10.dp)
                .background(
                    color = loginButtonBackground,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SearchCustomStock()
            SectionStockAndMovements()
            MovementType()
            SectionAmountCase()
            TotalPrice()
            SectionButton()
        }
    }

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
            isLoading = false,
            isCancel = true
        )
        ButtonSharedLS(
            modifier = Modifier.weight(weight = 1f),
            buttonText = "Guardar",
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
            warningError = null,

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
                warningError = null,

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
                warningError = null,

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

    ) {
        Column(
            modifier = Modifier.fillMaxWidth()
                .padding(all = 12.dp),
            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            horizontalAlignment = Alignment.Start
        ) {
            SectionSM(
                painter = painterResource(resource = Res.drawable.stacked),
                textColor = textStockAccent,
                iconTint = iconStock,
                backgroundIcon = backgroundIconStock,
                title = "Stock Disponible",
                description = "0",
                lastItem = "Unidades",
                backgroundContainer = backgroundStockContainer,
                borderContainer = borderStockContainer,
            )
            SectionSM(
                painter = painterResource(resource = Res.drawable.calendar),
                textColor = textDateAccent,
                iconTint = iconDate,
                backgroundIcon = backgroundIconDate,
                title = "Fecha de movimiento",
                description = "16/08/2025",
                lastItem = "Hoy",
                backgroundContainer = backgroundDateContainer,
                borderContainer = borderDateContainer,
            )


        }
    }
}

@Composable
fun MovementType() {
    SectionSM(
        title = "Tipo",
        description = "Compra a Proveedor",
        painter = painterResource(resource = Res.drawable.ic_cart),
        textColor = Color.Transparent,
        iconTint = iconType,
        backgroundIcon = backgroundIconType,
        backgroundContainer = backgroundTypeContainer,
        borderContainer = borderTypeContainer,
        lastItem = null
    )
}

@Composable
fun SectionSM(
    title: String,
    description: String,
    lastItem: String?,
    painter: Painter,
    textColor: Color,
    iconTint: Color,
    backgroundIcon: Color,
    backgroundContainer: Color,
    borderContainer: Color
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = backgroundContainer, shape = RoundedCornerShape(size = 16.dp))
            .border(
                width = 1.dp,
                color = borderContainer,
                shape = RoundedCornerShape(size = 16.dp)
            )

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
        ) {
            IconDesign(
                backgroundIcon = backgroundIcon,
                painter = painter,
                iconTint = iconTint
            )

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = 5.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(text = title, color = Color.Gray, fontWeight = FontWeight.W300)
                Text(text = description, color = Color.Black, fontWeight = FontWeight.SemiBold)

            }

            if (lastItem != null) {
                Box(
                    modifier = Modifier
                        .background(
                            color = backgroundIcon,
                            shape = RoundedCornerShape(size = 10.dp)
                        )
                        .padding(all = 8.dp),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(text = lastItem, color = textColor, fontWeight = FontWeight.SemiBold)

                }
            }


        }

    }

}

@Composable
fun IconDesign(
    backgroundIcon: Color,
    painter: Painter,
    iconTint: Color
) {
    Box(
        modifier = Modifier
            .size(size = 40.dp)
            .background(color = backgroundIcon, shape = RoundedCornerShape(size = 12.dp)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = "Stock",
            tint = iconTint,
            modifier = Modifier.size(size = 20.dp)
        )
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

