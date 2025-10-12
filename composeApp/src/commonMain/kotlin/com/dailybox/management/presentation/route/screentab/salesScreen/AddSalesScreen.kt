package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Absolute.spacedBy
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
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
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.SectionSM
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesType
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesUIState
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.SearchCustomShared
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.inputBorderColor
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.modalBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_time
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun AddSalesScreen(
    salesViewModel: SalesViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AddSalesBody(
            salesViewModel = salesViewModel,
            onBackClick = onBackClick,
            windowSizeClass = windowSizeClass
        )
    }
}

@Composable
fun AddSalesBody(
    windowSizeClass: WindowSizeClass,
    onBackClick: () -> Unit,
    salesViewModel: SalesViewModel
) {
    val salesUIState by salesViewModel.salesUIState.collectAsState()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)


    HandledCustomScreen(
        title = "Agregar Venta",
        onBackClick = onBackClick,
        contentHeader = {
            FirstSectionSales(designTokens)
        },
        content = {
            item {
                SecondSectionSales(
                    salesUIState = salesUIState,
                    designTokens = designTokens,
                    salesViewModel = salesViewModel
                )
            }
            item(key = "creditSection") {
                val creditRequester = remember { BringIntoViewRequester() }

                AnimatedVisibility(visible = salesUIState.salesType == SalesType.CREDIT) {
                    Box(
                        modifier = Modifier
                            .bringIntoViewRequester(creditRequester)
                            .animateContentSize()
                    ) {
                        CreditSection(designTokens = designTokens)
                    }

                    LaunchedEffect(Unit) {
                        delay(100)
                        creditRequester.bringIntoView()
                    }
                }
            }


            item {
                ActionButtonSales(designTokens = designTokens)
            }
        },
        designTokens = designTokens
    )
}

@Composable
fun ActionButtonSales(designTokens: DesignTokens) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        SectionButton(
            onCancel = {},
            onConfirm = {},
            isLoading = false,
            isTwoButton = true,
            designTokens = designTokens
        )
    }
}

@Composable
fun CreditSection(designTokens: DesignTokens) {
    SalesBoxShared(
        designTokens = designTokens,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.contentSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ClientSection(designTokens)
            StatePaid(designTokens)
        }
    }
}

@Composable
fun StatePaid(designTokens: DesignTokens) {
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
        designTokens = designTokens,
    )
}

@Composable
fun ClientSection(designTokens: DesignTokens) {
    SearchCustomShared(
        title = "Cliente",
        placeholder = "Seleccionar cliente...",
        designTokens = designTokens
    )
}

@Composable
fun SecondSectionSales(
    designTokens: DesignTokens,
    salesViewModel: SalesViewModel,
    salesUIState: SalesUIState
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        DateSales(designTokens = designTokens)
        TypeSales(
            salesUIState = salesUIState,
            designTokens = designTokens,
            salesViewModel = salesViewModel
        )
    }
}

@Composable
fun TypeSales(
    designTokens: DesignTokens,
    salesViewModel: SalesViewModel,
    salesUIState: SalesUIState
) {
    SalesBoxShared(
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tipo de venta",
                color = Color.Black,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = spacedBy(space = designTokens.spacing.contentSpacing)
            ) {
                TypeSection(
                    selected = salesUIState.salesType == SalesType.CASH,
                    modifier = Modifier.weight(weight = 1f),
                    title = "Contado",
                    onClick = {
                        salesViewModel.selectSalesType(salesType = SalesType.CASH)
                    },
                    designTokens = designTokens
                )
                TypeSection(
                    selected = salesUIState.salesType == SalesType.CREDIT,
                    modifier = Modifier.weight(weight = 1f),
                    title = "Crédito",
                    onClick = {
                        salesViewModel.selectSalesType(salesType = SalesType.CREDIT)
                    },
                    designTokens = designTokens
                )
            }
        }
    }
}

@Composable
fun TypeSection(
    selected: Boolean,
    modifier: Modifier,
    title: String,
    onClick: () -> Unit,
    designTokens: DesignTokens
) {
    Box(
        modifier = modifier
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            )
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            )
            .clickable { onClick() },
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.verticalCardContentSpacing),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.contentSpacing)
        ) {
            RadioButton(
                selected = selected,
                colors = RadioButtonDefaults.colors(
                    selectedColor = loginButtonBackground,
                    unselectedColor = Color.Gray

                ),
                onClick = onClick
            )

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
fun DateSales(designTokens: DesignTokens) {
    SalesBoxShared(
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Fecha de la venta",
                color = Color.Black,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Start,
                modifier = Modifier.fillMaxWidth()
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
                designTokens = designTokens,
            )
        }
    }
}

@Composable
fun FirstSectionSales(designTokens: DesignTokens) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(designTokens.spacing.contentSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SectionTitle(title = "Productos de la venta", designTokens)
        ProductSelector(designTokens)
        AddListSection(designTokens)
    }
}

@Composable
fun AddListSection(designTokens: DesignTokens) {
    val stroke = Stroke(
        width = 2f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)
    )
    val borderColor = loginButtonBackground

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = designTokens.spacing.verticalItemSpacing)
            .drawBehind {
                drawRoundRect(
                    color = Color.White,
                    cornerRadius = CornerRadius(designTokens.spacing.verticalItemSpacing.toPx())
                )
                drawRoundRect(
                    color = borderColor,
                    style = stroke,
                    cornerRadius = CornerRadius(designTokens.spacing.verticalItemSpacing.toPx())
                )
            }
            .padding(vertical = designTokens.spacing.cardPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = borderColor,
                modifier = Modifier.height(designTokens.components.dashboardIconSize)
            )
            Spacer(modifier = Modifier.width(width = designTokens.spacing.horizontalSpacing))
            Text(
                text = "Agregar a la lista",
                color = borderColor,
                fontSize = designTokens.typography.supportingContentFontSize,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TypeAndAmount(designTokens: DesignTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(space = designTokens.spacing.contentSpacing)
    ) {
        SelectedType(modifier = Modifier.weight(weight = 1f), designTokens = designTokens)
        AmountSection(modifier = Modifier.weight(weight = 1f), designTokens = designTokens)
    }
}

@Composable
fun TypeAndAmountBody(
    title: String,
    modifier: Modifier,
    designTokens: DesignTokens,
    content: @Composable () -> Unit
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = title,
            color = Color.Black,
            fontSize = designTokens.typography.supportingContentFontSize
        )
        content()
    }
}

@Composable
fun AmountSection(modifier: Modifier, designTokens: DesignTokens) {
    var number by remember { mutableStateOf(0) }

    TypeAndAmountBody(
        modifier = modifier,
        title = "Cantidad",
        designTokens = designTokens,
        content = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = 56.dp)
                    .border(
                        width = 1.dp,
                        color = inputBorderColor,
                        shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing)
                    ),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButtonSales(
                    imageVector = Icons.Default.Remove,
                    onClick = { if (number > 0) number-- }
                )

                Text(
                    text = number.toString(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold
                )

                IconButtonSales(
                    imageVector = Icons.Default.Add,
                    onClick = { number++ }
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
fun SelectedType(modifier: Modifier = Modifier, designTokens: DesignTokens) {
    val listType = listOf("Unidad", "Cajilla")
    var expanded by remember { mutableStateOf(false) }
    var selectedType by remember { mutableStateOf("") }
    var textFieldWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    TypeAndAmountBody(
        modifier = modifier,
        title = "Tipo de unidad",
        designTokens = designTokens,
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
                        .onSizeChanged { textFieldWidth = it.width },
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
                    shape = RoundedCornerShape(designTokens.spacing.verticalItemSpacing),
                    singleLine = true,
                )
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .width(with(density) { textFieldWidth.toDp() })
                        .exposedDropdownSize(true),
                    offset = DpOffset(x = 0.dp, y = designTokens.spacing.horizontalSpacing),
                    properties = PopupProperties(
                        focusable = false,
                        dismissOnBackPress = true,
                        dismissOnClickOutside = true
                    ),
                    shape = RoundedCornerShape(designTokens.spacing.verticalItemSpacing),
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
fun SectionTitle(title: String, designTokens: DesignTokens) {
    Text(
        text = title,
        fontSize = designTokens.typography.headerTitleFontSize,
        color = Color.Black,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Start
    )
}

@Composable
fun SalesBoxShared(designTokens: DesignTokens, content: @Composable (BoxScope) -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing)
            )
            .border(
                width = 1.dp,
                color = Color.LightGray,
                shape = RoundedCornerShape(designTokens.spacing.verticalItemSpacing)
            )
            .padding(all = designTokens.spacing.cardPadding),
        content = content
    )
}

@Composable
fun ProductSelector(designTokens: DesignTokens) {
    SalesBoxShared(designTokens = designTokens) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.cardPadding),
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
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.W600
                )
                Text(
                    text = "Selecciona y agrega a la lista",
                    fontSize = designTokens.typography.supportingContentFontSize,
                    color = Color.Gray
                )
            }
            SearchCustomShared(
                placeholder = "Seleccionar producto...",
                designTokens = designTokens
            )
            PriceCard(
                unitPrice = "$100.00",
                packPrice = "$250.00",
                designTokens = designTokens
            )
            TypeAndAmount(designTokens)
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color(0xFFE5E7EB)
            )
            SubTotalSection(designTokens)
        }
    }
}

@Composable
fun SubTotalSection(designTokens: DesignTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Subtotal:",
            color = Color.Black,
            fontSize = designTokens.typography.bodyFontSize
        )
        Text(
            text = "$100",
            color = loginButtonBackground,
            fontSize = designTokens.typography.headerTitleFontSize,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun PriceCard(
    unitPrice: String,
    packPrice: String,
    designTokens: DesignTokens
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                RoundedCornerShape(designTokens.spacing.verticalItemSpacing)
            )
            .border(
                1.dp,
                Color.LightGray,
                RoundedCornerShape(designTokens.spacing.verticalItemSpacing)
            )
            .padding(all = designTokens.spacing.verticalCardContentSpacing)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.horizontalSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            PriceDesign(
                title = "Precio por unidad:",
                price = unitPrice,
                designTokens = designTokens
            )

            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color.LightGray
            )

            PriceDesign(
                title = "Precio por cajilla:",
                price = packPrice,
                designTokens = designTokens
            )
        }
    }
}

@Composable
fun PriceDesign(
    title: String,
    price: String,
    designTokens: DesignTokens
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
            fontSize = designTokens.typography.bodyFontSize
        )
        Text(
            text = price,
            color = loginButtonBackground,
            fontWeight = FontWeight.Bold,
            fontSize = designTokens.typography.bodyFontSize
        )
    }
}