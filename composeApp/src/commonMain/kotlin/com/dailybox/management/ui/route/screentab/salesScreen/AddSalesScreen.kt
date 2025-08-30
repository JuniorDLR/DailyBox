package com.dailybox.management.ui.route.screentab.salesScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.PopupProperties
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.SectionSM
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.ui.route.shared.SearchCustomShared
import com.dailybox.management.ui.theme.inputBorderColor
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.modalBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_time
import org.jetbrains.compose.resources.painterResource


@Composable
fun AddSalesScreen(
    onBackClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AddSalesBody(
            onBackClick = onBackClick
        )
    }
}

@Composable
fun AddSalesBody(onBackClick: () -> Unit) {

    var isCredit by remember { mutableStateOf(value = false) }


    HandledCustomScreen(
        title = "Agregar Venta",
        onBackClick = onBackClick,
        contentBody = {
            FirstSectionSales()
        },
        content = {
            item {
                SecondSectionSales()
            }
            if (!isCredit) {
                item {
                    CreditSection()
                }
            }
            item {
                ActionButtonSales()
            }
        }
    )


}

@Composable
fun ActionButtonSales() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        SectionButton(
            onCancel = {},
            onConfirm = {},
            isLoading = false,
            isTwoButton = true
        )
    }
}

@Composable
fun CreditSection() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        ClientSection()
        StatePaid()
    }
}

@Composable
fun StatePaid() {
    SectionSM(
        title = "Estado de pago ",
        description = "Deuda activa",
        lastItem = null,
        painter = painterResource(resource = Res.drawable.ic_time),
        textColor = Color.Black,
        iconTint = loginButtonBackground,
        backgroundIcon = Color.Transparent,
        backgroundContainer = Color.White,
        borderContainer = Color.LightGray,
    )
}

@Composable
fun ClientSection() {
    SearchCustomShared(
        title = "Cliente",
        placeholder = "Seleccionar producto..."
    )

}

@Composable
fun SecondSectionSales() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DateSales()
        TypeSales()

    }
}

@Composable
fun TypeSales() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Tipo de venta",
            color = Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = spacedBy(space = 10.dp)
        ) {
            TypeSection(
                modifier = Modifier.weight(weight = 1f),
                title = "Contado",
                description = "Pago inmediato",
                onClick = {}
            )
            TypeSection(
                modifier = Modifier.weight(weight = 1f),
                title = "Crédito",
                description = "Pago posterior",
                onClick = {}
            )

        }

    }
}

@Composable
fun TypeSection(
    modifier: Modifier,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .background(
                color = Color.White, shape = RoundedCornerShape(size = 16.dp)
            ).border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(size = 16.dp)
            ).clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
        ) {
            RadioButton(selected = false, onClick = {})

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = 5.dp),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = description,
                    color = Color.LightGray
                )

            }
        }
    }
}

@Composable
fun DateSales() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Fecha de la venta",
            color = Color.Black,
            fontSize = 14.sp,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start
        )
        SectionSM(
            title = "Viernes, 29 de agosto de 2025",
            description = "Fecha automática",
            lastItem = null,
            painter = painterResource(resource = Res.drawable.ic_calendar),
            textColor = Color.Black,
            iconTint = loginButtonBackground,
            backgroundIcon = Color.Transparent,
            backgroundContainer = Color.White,
            borderContainer = Color.LightGray,
        )
    }
}

@Composable
fun FirstSectionSales() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionTitle(title = "Productos de la venta")
        ProductSelector()
        AddListSection()
    }
}

@Composable
fun AddListSection() {
    val stroke = Stroke(
        width = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)
    )
    val borderColor = loginButtonBackground

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp)
            .drawBehind {
                drawRoundRect(
                    color = Color.White,
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
                drawRoundRect(
                    color = borderColor,
                    style = stroke,
                    cornerRadius = CornerRadius(12.dp.toPx())
                )
            }
            .padding(vertical = 16.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = borderColor
            )
            Spacer(modifier = Modifier.width(width = 8.dp))
            Text(
                text = "Agregar a la lista",
                color = borderColor,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TypeAndAmount() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(space = 10.dp)
    ) {
        SelectedType(modifier = Modifier.weight(weight = 1f))
        AmountSection(modifier = Modifier.weight(weight = 1f))


    }
}

@Composable
fun TypeAndAmountBody(
    title: String,
    modifier: Modifier,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = 5.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = title, color = Color.Black, fontSize = 14.sp)
        content()
    }
}

@Composable
fun AmountSection(modifier: Modifier) {
    var number by remember { mutableStateOf(0) }

    TypeAndAmountBody(
        modifier = modifier,
        title = "Cantidad",
        content = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = 56.dp)
                    .border(
                        width = 1.dp,
                        color = inputBorderColor,
                        shape = RoundedCornerShape(size = 12.dp)
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButtonSales(
                    imageVector = Icons.Default.Remove,
                    onClick = {
                        if (number > 0) {
                            number--
                        }
                    }
                )

                Text(
                    text = number.toString(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButtonSales(
                    imageVector = Icons.Default.Add,
                    onClick = {
                        number++
                    }
                )
            }
        }
    )
}

@Composable
fun IconButtonSales(
    imageVector: ImageVector,
    onClick: () -> Unit
) {
    IconButton(
        onClick = onClick,
        colors = IconButtonDefaults.iconButtonColors(
            containerColor = Color.LightGray,
        )
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = "Restar cantidad",
            tint = Color.Black
        )
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectedType(modifier: Modifier = Modifier) {
    val listType = listOf("Unidad", "Cajilla")
    var expanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("") }
    var textFieldWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    TypeAndAmountBody(
        modifier = modifier,
        title = "Tipo de unidad",
        content = {
            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryEditable, enabled = true)
                        .fillMaxWidth()
                        .height(TextFieldDefaults.MinHeight)
                        .onSizeChanged {
                            textFieldWidth = it.width
                        },
                    readOnly = true,
                    value = selectedType,
                    onValueChange = {},
                    placeholder = { Text("Selecciona un tipo...") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedBorderColor = inputBorderColor,
                        focusedBorderColor = inputBorderColor,
                        unfocusedTextColor = Color.Black,
                        focusedTextColor = Color.Black,
                    ),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .width(with(density) { textFieldWidth.toDp() })
                        .exposedDropdownSize(true),
                    offset = DpOffset(x = 0.dp, y = 8.dp),
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    ),
                    shape = RoundedCornerShape(12.dp),
                    containerColor = modalBackground,
                    border = BorderStroke(1.dp, inputBorderColor)
                ) {
                    listType.forEach { item ->
                        val isSelected = item == selectedType
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) loginButtonBackground else Color.Black
                                )
                            },
                            onClick = {
                                selectedType = item
                                expanded = false
                            },
                            leadingIcon = {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Outlined.Check,
                                        contentDescription = "Selected",
                                        tint = loginButtonBackground
                                    )
                                }
                            },
                            contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding,
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun SectionTitle(title: String) {
    Text(
        text = title,
        fontSize = 16.sp,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Start
    )
}

@Composable
fun ProductSelector() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(12.dp))
            .border(1.dp, Color.LightGray, shape = RoundedCornerShape(12.dp))
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Producto",
                    color = Color.Black,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.W600
                )
                Text(
                    text = "Selecciona y agrega a la lista",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
            SearchCustomShared(placeholder = "Seleccionar producto...")
            PriceCard(
                unitPrice = "$100.00",
                packPrice = "$250.00"
            )
            TypeAndAmount()
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color(0xFFE5E7EB)
            )
            SubTotalSection()
        }
    }
}

@Composable
fun SubTotalSection() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Subtotal:",
            color = Color.Black,
            fontSize = 15.sp
        )
        Text(
            text = "$100",
            color = loginButtonBackground,
            fontSize = 17.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PriceCard(
    unitPrice: String,
    packPrice: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, RoundedCornerShape(12.dp))
            .border(1.dp, Color.LightGray, RoundedCornerShape(12.dp))
            .padding(all = 12.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PriceDesign(title = "Precio por unidad:", price = unitPrice)

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color.LightGray
            )

            PriceDesign(title = "Precio por cajilla:", price = packPrice)
        }
    }
}

@Composable
fun PriceDesign(
    title: String,
    price: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            color = Color.Black,
            fontSize = 15.sp
        )
        Text(
            text = price,
            color = loginButtonBackground,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp
        )

    }
}