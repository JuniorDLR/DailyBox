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
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import com.dailybox.management.util.DateUtils
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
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
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import com.dailybox.management.util.ToastManager
import com.dailybox.management.util.ToastDurationType
import org.koin.compose.getKoin
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.PopupProperties
import com.dailybox.management.data.entities.DebtorEntity
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.EmptyContent
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.SectionSM
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SaleField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesInfoCardContent
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesType
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesUIState
import com.dailybox.management.presentation.route.screentab.salesScreen.model.TypeOfUnit
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.DropdownSearchBar
import com.dailybox.management.presentation.route.shared.SearchCustomShared
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.inputBorderColor
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.modalBackground
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_calendar
import kotlinx.coroutines.delay
import org.jetbrains.compose.resources.painterResource


fun formatCordobas(amount: Double?, fallback: String = "C$0"): String {
    if (amount == null) return fallback
    val rounded = amount.toInt()
    val integerPart = rounded.toString().reversed().chunked(3).joinToString(",").reversed()
    return "C$$integerPart"
}



@Composable
fun AddSalesScreen(
    toastManager: ToastManager = getKoin().get(),
    salesViewModel: SalesViewModel,
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AddSalesBody(
            salesViewModel = salesViewModel,
            onBackClick = onBackClick,
            windowSizeClass = windowSizeClass,
            toastManager = toastManager
        )
    }
}

@Composable
fun AddSalesBody(
    windowSizeClass: WindowSizeClass, 
    onBackClick: () -> Unit, 
    salesViewModel: SalesViewModel,
    toastManager: ToastManager
) {
    val salesUIState by salesViewModel.salesUIState.collectAsState()
    val cartItems = salesUIState.cartItems
    val filteredCount by salesViewModel.filteredCount.collectAsState()
    val filteredProducts by salesViewModel.filteredProducts.collectAsState()
    val filteredDebts by salesViewModel.filteredDebts.collectAsState()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val isActionSuccessful = salesUIState.isActionSuccessful

    var isDialog by rememberSaveable { mutableStateOf(value = false) }


    HandledCustomScreen(
        title = if (salesUIState.isUpdate) "Editar Venta" else "Agregar Venta",
        onBackClick = onBackClick, contentHeader = {
            FirstSectionSales(
                filteredProducts = filteredProducts,
                salesViewModel = salesViewModel,
                designTokens = designTokens,
                salesUIState = salesUIState
            )
        }, actions = {
            BadgedBox(modifier = Modifier.padding(end = 16.dp).size(38.dp).clickable {
                isDialog = !isDialog
            }, badge = {
                if (filteredCount > 0) {
                    Badge(
                        modifier = Modifier.offset(x = (-2).dp, y = (-5).dp).size(22.dp),
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = Color.White
                    ) {
                        Text(
                            text = filteredCount.toString(),
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                            fontWeight = FontWeight.Bold
                        )
                    }

                }
            }) {
                Icon(
                    imageVector = Icons.Filled.ShoppingCart,
                    contentDescription = "Carrito de compras",
                    modifier = Modifier.size(32.dp),
                )
            }

        }, content = {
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
                        modifier = Modifier.bringIntoViewRequester(creditRequester)
                            .animateContentSize()
                    ) {
                        CreditSection(
                            salesUIState = salesUIState,
                            designTokens = designTokens,
                            filteredDebts = filteredDebts,
                            salesViewModel = salesViewModel
                        )
                    }

                    LaunchedEffect(Unit) {
                        delay(timeMillis = 100)
                        creditRequester.bringIntoView()
                    }
                }
            }

        }, bottomBar = {
            Box(
                modifier = Modifier.fillMaxWidth().padding(
                    start = designTokens.spacing.dialogItemPaddingHorizontal,
                    end = designTokens.spacing.dialogItemPaddingHorizontal,
                    top = 8.dp,
                    bottom = 16.dp
                ), contentAlignment = Alignment.Center
            ) {
                ButtonSharedLS(
                    modifier = Modifier.widthIn(min = 200.dp, max = 300.dp),
                    buttonText = if (salesUIState.isUpdate) "Actualizar Venta" else "Guardar Venta",
                    onClicked = {
                        salesViewModel.saveSale {
                            onBackClick()
                        }
                    },
                    isLoading = false,
                    designTokens = designTokens
                )
            }
        }, designTokens = designTokens
    )

    if (isDialog) {
        ProductSaleDialog(
            salesUIState = salesUIState,
            salesViewModel = salesViewModel,
            cartItems = cartItems,
            designTokens = designTokens,
            onDismissRequest = {
                isDialog = !isDialog
            })
    }
    
    if (salesUIState.validationErrorDialog != null) {
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { salesViewModel.dismissErrorDialog() },
            title = { Text(text = "Stock Insuficiente") },
            text = { Text(text = salesUIState.validationErrorDialog ?: "") },
            confirmButton = {
                TextButton(
                    onClick = { salesViewModel.dismissErrorDialog() }
                ) {
                    Text(
                        text = "Entendido",
                        color = loginButtonBackground
                    )
                }
            },
            containerColor = Color.White,
            textContentColor = Color.Black,
            titleContentColor = Color.Black
        )
    }

    if (isActionSuccessful) {
        toastManager.showToast(
            message = if (salesUIState.isUpdate) "Venta actualizada" else "Venta registrada",
            toastDurationType = ToastDurationType.SHORT
        )
    }
}

@Composable
fun ProductSaleDialog(
    designTokens: DesignTokens,
    onDismissRequest: () -> Unit,
    cartItems: List<SalesField>,
    salesViewModel: SalesViewModel,
    salesUIState: SalesUIState
) {
    Dialog(
        onDismissRequest = onDismissRequest, properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier.fillMaxWidth().heightIn(min = 300.dp, max = 600.dp)
                .padding(horizontal = 16.dp, vertical = 24.dp).background(
                    color = Color.White,
                    shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
                )
        ) {
            Column(
                modifier = Modifier.fillMaxSize().padding(all = designTokens.spacing.screenPadding),
                verticalArrangement = Arrangement.spacedBy(designTokens.spacing.dialogSpacing)
            ) {
                ProductSaleDialogHeader(designTokens = designTokens)
                HorizontalDivider(
                    modifier = Modifier,
                    thickness = DividerDefaults.Thickness,
                    color = DividerDefaults.color
                )

                if (cartItems.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(weight = 1f), contentAlignment = Alignment.Center
                    ) {
                        EmptyContent(
                            designTokens = designTokens, title = "La lista esta vacia."
                        )
                    }
                } else {
                    ProductSaleDialogContent(
                        cartItems = cartItems,
                        modifier = Modifier.weight(1f),
                        designTokens = designTokens,
                        salesViewModel = salesViewModel
                    )
                }

                HorizontalDivider(
                    modifier = Modifier,
                    thickness = DividerDefaults.Thickness,
                    color = DividerDefaults.color
                )

                ProductSaleDialogButtons(
                    onDismissRequest = onDismissRequest,
                    designTokens = designTokens,
                    salesUIState = salesUIState,
                )
            }
        }
    }
}

@Composable
fun ProductSaleDialogButtons(
    salesUIState: SalesUIState,
    onDismissRequest: () -> Unit,
    designTokens: DesignTokens
) {
    val totalValue = salesUIState.salesField.total.value
    val total = formatCordobas(totalValue, "C$0.00")
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Total:",
                color = Color.Gray,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Start,
            )

            Text(
                text = total,
                color = splashBackground,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Start,
            )

        }
        Box(
            modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.BottomEnd
        ) {
            OutlinedButton(onClick = onDismissRequest) {
                Text(
                    text = "Cerrar",
                    color = Color.Black,
                    fontSize = designTokens.typography.supportingContentFontSize,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
fun ProductSaleDialogContent(
    salesViewModel: SalesViewModel,
    modifier: Modifier = Modifier,
    designTokens: DesignTokens,
    cartItems: List<SalesField>
) {
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth().fillMaxHeight(),
        verticalArrangement = Arrangement.spacedBy(designTokens.spacing.verticalItemSpacing),
        contentPadding = PaddingValues(vertical = 8.dp)
    ) {
        itemsIndexed(
            items = cartItems,
            key = { index, item -> "${item.searchProductClick.value ?: ""}-$index" }) { index, item ->
            ProductItemCard(
                item = item,
                designTokens = designTokens,
                onDelete = {
                    salesViewModel.removeAt(index = index)
                },
                onIncrease = {
                    salesViewModel.increaseCartItem(index)
                },
                onDecrease = {
                    salesViewModel.decreaseCartItem(index)
                }
            )
        }
    }
}

@Composable
private fun ProductItemCard(
    designTokens: DesignTokens,
    onDelete: () -> Unit,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    item: SalesField
) {
    val amount = item.amount.value ?: 0
    val price = when (item.typeOfUnit.value) {
        TypeOfUnit.UNIT -> item.priceForUnits.value ?: 0.0
        TypeOfUnit.BOX -> item.priceForBox.value ?: 0.0
        else -> 0.0
    }

    val subtotalByProduct = amount * price

    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(), designTokens = designTokens
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(all = designTokens.spacing.contentSpacing),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Side: Name, Quantity+Unit, Subtotal (Restored)
            Column(
                verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = item.searchProductClick.value ?: "Sin nombre",
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.bodyMedium
                )

                Text(
                    text = "$amount ${item.typeOfUnit.value?.toSaleString()}", 
                    color = Color.Gray,
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = formatCordobas(subtotalByProduct),
                    color = splashBackground,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.bodyMedium
                )
            }

            // Right Side: Controls and Delete (Where the Delete button was)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(start = 8.dp)
            ) {
                // Decrease Button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Color.LightGray, androidx.compose.foundation.shape.CircleShape)
                        .clickable(onClick = onDecrease),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Remove,
                        contentDescription = "Disminuir",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }

                Text(
                    text = amount.toString(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )

                // Increase Button
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .border(1.dp, Color.LightGray, androidx.compose.foundation.shape.CircleShape)
                        .clickable(onClick = onIncrease),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Aumentar",
                        tint = Color.Gray,
                        modifier = Modifier.size(16.dp)
                    )
                }
                
                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Eliminar",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(24.dp)
                        .clickable(onClick = onDelete)
                )
            }
        }
    }
}

@Composable
fun ProductSaleDialogHeader(
    designTokens: DesignTokens
) {

    Box(
        modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart
    ) {
        Text(
            text = "Productos en la lista",
            color = Color.Black,
            fontSize = designTokens.typography.headerTitleFontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            textAlign = TextAlign.Start,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun CreditSection(
    filteredDebts: List<DebtorEntity>,
    designTokens: DesignTokens,
    salesUIState: SalesUIState,
    salesViewModel: SalesViewModel
) {

    val hasReturnableProducts = salesUIState.cartItems.any { 
        it.typeOfUnit.value == TypeOfUnit.UNIT 
    }

    LaunchedEffect(hasReturnableProducts) {
        if (!hasReturnableProducts && salesUIState.salesField.isBaseOfDeb.value == true) {
            salesViewModel.onValueSaleChanged(
                field = SaleField.BASE_OF_DEBT,
                value = false
            )
        }
    }
    val description = if (hasReturnableProducts) {
        "El cliente se llevará el producto retornable sin pagar el envase ahora"
    } else {
        "No hay productos retornables en el carrito (solo cajillas)"
    }
    
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth().heightIn(min = 250.dp), designTokens = designTokens
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().fillMaxHeight(),
            verticalArrangement = Arrangement.Top,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ClientSection(
                filteredDebts = filteredDebts,
                designTokens = designTokens,
                salesUIState = salesUIState,
                salesViewModel = salesViewModel
            )
            AnimatedVisibility(visible = salesUIState.salesField.searchClientClick.value.isNullOrEmpty()) {
                EmptyClient(designTokens = designTokens)
            }

            if (salesUIState.isClick) {
                Box(
                    modifier = Modifier.fillMaxWidth()
                        .padding(all = designTokens.spacing.cardPadding),
                    contentAlignment = Alignment.Center
                ) {
                    InfoCardWithOptionalElements(
                        salesInfoCardContent = SalesInfoCardContent(
                            modifier = Modifier,
                            designTokens = designTokens,
                            title = "Deberá envase en esta venta",
                            titleColor = Color(0XFF1d5cbb),
                            description = description,
                            descriptionColor = Color(0XFF1463ed),
                            backgroundColor = Color(0XFFeff7ff),
                            borderColor = Color(0XFFbedbff),
                            showCheckbox = true,
                            checkboxChecked = salesUIState.salesField.isBaseOfDeb.value == true,
                            checkboxEnabled = hasReturnableProducts,
                            checkboxCheckedColor = Color(0XFF145dfd),
                            onCheckboxChange = {
                                salesViewModel.onValueSaleChanged(
                                    field = SaleField.BASE_OF_DEBT,
                                    value = it
                                )
                            }

                        ))
                }
            }

            // Spacer to fill remaining space
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun InfoCardWithOptionalElements(
    salesInfoCardContent: SalesInfoCardContent
) {
    val (modifier, designTokens, title, titleColor, description, descriptionColor, backgroundColor, borderColor, icon, iconTint, showDetailsButton, detailsButtonTextColor, onDetailsClick, showCheckbox, checkboxChecked, checkboxEnabled, onCheckboxChange, checkboxCheckedColor) = salesInfoCardContent
    Box(
        modifier = modifier.fillMaxWidth().background(
            color = backgroundColor,
            shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape)
        ).border(
            width = 1.dp,
            color = borderColor,
            shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape)
        ).padding(all = designTokens.spacing.cardPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.horizontalSpacing)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(designTokens.spacing.contentSpacing)
            ) {
                if (icon != null) {

                    Box(
                        modifier = Modifier.size(designTokens.components.sizeBox).background(
                            color = iconTint.copy(alpha = 0.1f),
                            shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape)
                        ), contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = iconTint,
                            modifier = Modifier.size(designTokens.components.expandedIconSize * 0.7f)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = titleColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = designTokens.typography.bodyFontSize
                    )
                    Text(
                        text = description,
                        color = descriptionColor,
                        fontSize = designTokens.typography.supportingContentFontSize
                    )
                }

                if (showCheckbox) {
                    Checkbox(
                        checked = checkboxChecked,
                        onCheckedChange = if (checkboxEnabled) onCheckboxChange else null,
                        enabled = checkboxEnabled,
                        colors = CheckboxDefaults.colors(
                            checkedColor = checkboxCheckedColor,
                            uncheckedColor = Color.Gray,
                            disabledCheckedColor = Color.Gray.copy(alpha = 0.5f),
                            disabledUncheckedColor = Color.Gray.copy(alpha = 0.3f)
                        )
                    )
                }
            }

            if (showDetailsButton) {
                TextButton(
                    onClick = onDetailsClick, modifier = Modifier.align(Alignment.End)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Ver más detalles",
                            color = detailsButtonTextColor,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = "Ver más detalles",
                            tint = detailsButtonTextColor
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmptyClient(
    designTokens: DesignTokens
) {

    Box(
        modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(all = designTokens.spacing.dialogPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Filtro vacio",
                tint = Color.Gray,
                modifier = Modifier.size(size = 60.dp)
            )
            Spacer(modifier = Modifier.height(height = 10.dp))
            Text(
                text = "Escribe para buscar un cliente",
                color = Color.Gray,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontFamily = FontFamily.SansSerif,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }

}


@Composable
fun ClientSection(
    filteredDebts: List<DebtorEntity>,
    designTokens: DesignTokens,
    salesUIState: SalesUIState,
    salesViewModel: SalesViewModel
) {
    val isLoading = salesUIState.processState == ProcessState.Loading

    val searchClient = salesUIState.salesField.searchClientClick.value
    SearchCustomShared(
        designTokens = designTokens, isFilterRealTime = true, customizableSearchBar = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .padding(all = designTokens.spacing.cardPadding),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Cliente",
                            color = Color.Black,
                            fontSize = designTokens.typography.headerTitleFontSize,
                            fontWeight = FontWeight.W300,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Start,
                        )

                        if (salesUIState.isClick) {
                            IconButton(onClick = {
                                salesViewModel.onClickChanged()
                            }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cerrar",
                                    tint = Color.Gray,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    if (salesUIState.isClick && searchClient != null) {
                        Text(
                            text = searchClient,
                            color = Color.Black,
                            fontSize = designTokens.typography.headerTitleFontSize,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.SansSerif,
                            textAlign = TextAlign.Start,
                            modifier = Modifier.fillMaxWidth()
                                .padding(start = designTokens.spacing.cardPadding)
                        )
                    }
                }

                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth().height(1.dp),
                    thickness = DividerDefaults.Thickness,
                    color = Color(0xFFE5E7EB)
                )
                AnimatedVisibility(visible = !salesUIState.isClick) {
                    Box(
                        modifier = Modifier.fillMaxWidth()
                            .padding(horizontal = designTokens.spacing.cardPadding)
                    ) {
                        DropdownSearchBar(
                            isReadOnly = false,
                            query = searchClient ?: "",
                            onQueryChange = { newQuery ->
                                salesViewModel.onFieldSearchClientChange(name = newQuery)
                            },
                            searchResults = filteredDebts,
                            onResultClick = { result ->
                                val displayName = "${result.firstName} ${result.lastName}"
                                salesViewModel.onFieldSearchClientChange(
                                    name = displayName, isClick = true, idDebtor = result.id
                                )
                            },
                            onClearClick = {
                                salesViewModel.onFieldSearchClientChange(name = "")
                            },
                            designTokens = designTokens,
                            warningError = salesUIState.salesField.searchClientClick.error,
                            isLoading = isLoading,
                            placeholder = "Buscar cliente...",
                            itemContent = { result ->
                                val displayName = "${result.firstName} ${result.lastName}"
                                ListItem(
                                    colors = ListItemDefaults.colors(
                                        containerColor = appBackgroundColor
                                    ), headlineContent = { Text(displayName) })
                            },
                        )
                    }
                }
            }
        })
}


@Composable
fun SecondSectionSales(
    designTokens: DesignTokens, salesViewModel: SalesViewModel, salesUIState: SalesUIState
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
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
    designTokens: DesignTokens, salesViewModel: SalesViewModel, salesUIState: SalesUIState
) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(), designTokens = designTokens
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(all = designTokens.spacing.cardPadding),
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
        modifier = modifier.background(
            color = Color.White,
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
        ).border(
            width = 1.dp,
            color = Color.LightGray,
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
        ).clickable { onClick() },
    ) {
        Row(
            modifier = Modifier.fillMaxWidth()
                .padding(all = designTokens.spacing.verticalCardContentSpacing),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.contentSpacing)
        ) {
            RadioButton(
                selected = selected, colors = RadioButtonDefaults.colors(
                    selectedColor = loginButtonBackground, unselectedColor = Color.Gray

                ), onClick = onClick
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
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(), designTokens = designTokens
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(all = designTokens.spacing.cardPadding),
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
                title = DateUtils.formatDateTimeSpanish(DateUtils.now()),
                description = "Fecha automática",
                lastItem = null,
                painter = painterResource(resource = Res.drawable.ic_calendar),
                textColor = Color.Black,
                iconTint = loginButtonBackground,
                backgroundIcon = Color.Transparent,
                backgroundContainer = appBackgroundColor.copy(alpha = 0.5f),
                borderContainer = Color.LightGray,
                designTokens = designTokens,
            )
        }
    }
}

@Composable
fun FirstSectionSales(
    designTokens: DesignTokens,
    salesUIState: SalesUIState,
    salesViewModel: SalesViewModel,
    filteredProducts: List<ProductWithUnits>
) {
    val isLoading = salesUIState.processState == ProcessState.Loading

    val unitPrice = formatCordobas(salesUIState.salesField.priceForUnits.value, "esperando...")
    val packPrice = formatCordobas(salesUIState.salesField.priceForBox.value, "esperando...")
    val stockAvailableValue = salesUIState.salesField.stockAvailable.value

    val stockAvailableText = when (stockAvailableValue) {
        0 -> "0"
        null -> "esperando..."
        else -> stockAvailableValue.toString()
    }


    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(), designTokens = designTokens
    ) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(all = designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(designTokens.spacing.cardPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SectionTitle(title = "Productos de la venta", designTokens)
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
                designTokens = designTokens, isFilterRealTime = true, customizableSearchBar = {
                    DropdownSearchBar(
                        isReadOnly = false,
                        query = salesUIState.salesField.searchProductClick.value ?: "",
                        onQueryChange = { newQuery ->
                            salesViewModel.onFieldSearchChange(name = newQuery)
                        },
                        searchResults = filteredProducts,
                        onResultClick = { result ->
                            val displayName = "${result.product.name} ${result.product.measure}"
                            salesViewModel.onFieldSearchChange(
                                name = displayName,
                                isClick = true,
                                idProductInput = result.product.idProduct
                            )
                        },
                        onClearClick = {
                            salesViewModel.onFieldSearchChange(name = "")
                            salesViewModel.setFieldEmpty()
                        },
                        designTokens = designTokens,
                        warningError = salesUIState.salesField.searchProductClick.error,
                        isLoading = isLoading,
                        placeholder = "Buscar producto...",
                        itemContent = { result ->
                            val name = "${result.product.name} ${result.product.measure}"
                            ListItem(
                                colors = ListItemDefaults.colors(
                                    containerColor = appBackgroundColor
                                ), headlineContent = { Text(name) })
                        },
                    )
                })
            PriceCard(
                unitPrice = unitPrice,
                packPrice = packPrice,
                stockAvailable = stockAvailableText,
                designTokens = designTokens
            )
            salesUIState.salesField.stockAvailable.error?.let {
                Text(
                    text = it,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Normal
                )
            }
            TypeAndAmount(
                designTokens = designTokens,
                salesUIState = salesUIState,
                salesViewModel = salesViewModel
            )
            salesUIState.salesField.typeOfUnit.error?.let {
                Text(
                    text = it,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Normal
                )
            }
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth().height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color(0xFFE5E7EB)
            )
            SubTotalSection(designTokens = designTokens, salesUIState = salesUIState)

            AddListSection(
                designTokens = designTokens, onClick = {
                    salesViewModel.addSaleToList()
                }, isEnabled = (salesUIState.salesField.amount.value ?: 0) > 0
            )
            salesUIState.cartItemsError?.let { errorMessage ->
                Text(
                    text = errorMessage,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.error,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Normal
                )
            }

        }
    }
}

@Composable
fun AddListSection(designTokens: DesignTokens, onClick: () -> Unit, isEnabled: Boolean = true) {
    val stroke = Stroke(
        width = 2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 15f), 0f)
    )
    val borderColor = if (isEnabled) loginButtonBackground else Color.Gray
    val textColor = if (isEnabled) borderColor else Color.Gray
    val iconTint = if (isEnabled) borderColor else Color.Gray

    Box(
        modifier = Modifier.fillMaxWidth().padding(top = designTokens.spacing.verticalItemSpacing)
            .clickable(enabled = isEnabled) {
                if (isEnabled) {
                    onClick()
                }
            }.drawBehind {
                drawRoundRect(
                    color = Color.White,
                    cornerRadius = CornerRadius(designTokens.spacing.verticalItemSpacing.toPx())
                )
                drawRoundRect(
                    color = borderColor,
                    style = stroke,
                    cornerRadius = CornerRadius(designTokens.spacing.verticalItemSpacing.toPx())
                )
            }.padding(vertical = designTokens.spacing.cardPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = "Add",
                tint = iconTint,
                modifier = Modifier.height(designTokens.components.dashboardIconSize)
            )
            Spacer(modifier = Modifier.width(width = designTokens.spacing.horizontalSpacing))
            Text(
                text = "Agregar a la lista",
                color = textColor,
                fontSize = designTokens.typography.supportingContentFontSize,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun TypeAndAmount(
    designTokens: DesignTokens, salesUIState: SalesUIState, salesViewModel: SalesViewModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = spacedBy(space = designTokens.spacing.contentSpacing)
    ) {
        SelectedType(
            modifier = Modifier.weight(weight = 1f),
            designTokens = designTokens,
            salesViewModel = salesViewModel,
            salesUIState = salesUIState
        )
        AmountSection(
            modifier = Modifier.weight(weight = 1f),
            designTokens = designTokens,
            salesUIState = salesUIState,
            salesViewModel = salesViewModel
        )
    }
}

@Composable
fun TypeAndAmountBody(
    title: String, modifier: Modifier, designTokens: DesignTokens, content: @Composable () -> Unit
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
fun AmountSection(
    modifier: Modifier,
    designTokens: DesignTokens,
    salesUIState: SalesUIState,
    salesViewModel: SalesViewModel
) {

    val number = if (salesUIState.salesField.typeOfUnit.value == TypeOfUnit.BOX) {
        salesUIState.salesField.unitsPerBox ?: 0
    } else {
        salesUIState.salesField.amount.value ?: 0
    }
    val isProductSelected = salesUIState.salesField.idProduct.value != null
    val isEnabled = salesUIState.salesField.typeOfUnit.value != TypeOfUnit.BOX && isProductSelected

    TypeAndAmountBody(
        modifier = modifier, title = "Cantidad", designTokens = designTokens, content = {
            Row(
                modifier = Modifier.fillMaxWidth().height(height = 56.dp).border(
                    width = 1.dp,
                    color = inputBorderColor,
                    shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing)
                ), verticalAlignment = Alignment.CenterVertically
            ) {
                IconButtonSales(
                    enabled = isEnabled,
                    imageVector = Icons.Default.Remove, onClick = {
                        number.let {
                            if (it > 0) {
                                salesViewModel.onValueSaleChanged(
                                    field = SaleField.DECREASE, value = 1
                                )
                            }
                        }
                    })

                Text(
                    text = number.toString(),
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    color = Color.Black,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold
                )

                IconButtonSales(
                    enabled = isEnabled,
                    imageVector = Icons.Default.Add, onClick = {
                        salesViewModel.onValueSaleChanged(
                            field = SaleField.INCREASE, value = 1
                        )
                    })
            }
        })
}

@Composable
fun IconButtonSales(
    imageVector: ImageVector,
    onClick: () -> Unit,
    enabled: Boolean = true
) {
    IconButton(
        enabled = enabled,
        onClick = onClick, colors = IconButtonDefaults.iconButtonColors(
            containerColor = if (enabled) appBackgroundColor.copy(alpha = 0.3f) else Color.LightGray.copy(
                alpha = 0.3f
            ),
        )
    ) {
        Icon(
            imageVector = imageVector,
            contentDescription = "Restar cantidad",
            tint = if (enabled) Color.Black else Color.Gray
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SelectedType(
    salesUIState: SalesUIState,
    modifier: Modifier = Modifier,
    designTokens: DesignTokens,
    salesViewModel: SalesViewModel
) {

    val types = TypeOfUnit.entries
    var expanded by remember { mutableStateOf(false) }
    val selectedType = salesUIState.salesField.typeOfUnit.value ?: TypeOfUnit.IDL

    var textFieldWidth by remember { mutableStateOf(0) }
    val density = LocalDensity.current

    val isProductSelected = salesUIState.salesField.idProduct.value != null

    TypeAndAmountBody(
        modifier = modifier,
        title = "Tipo de unidad",
        designTokens = designTokens,
        content = {
            ExposedDropdownMenuBox(
                expanded = expanded ,
                onExpandedChange = {
                    if (isProductSelected) {
                        expanded = !expanded
                    }
                },
            ) {
                OutlinedTextField(
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .height(TextFieldDefaults.MinHeight)
                        .onSizeChanged { textFieldWidth = it.width },
                    readOnly = true,
                    value = selectedType.toSaleString(),
                    placeholder = { Text("Selecciona un tipo...") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    shape = RoundedCornerShape(designTokens.spacing.verticalItemSpacing),
                    singleLine = true,
                    isError = salesUIState.salesField.typeOfUnit.error != null,
                    onValueChange = {},
                    colors = OutlinedTextFieldDefaults.colors(
                        errorBorderColor = MaterialTheme.colorScheme.error,
                        unfocusedBorderColor = inputBorderColor,
                        focusedBorderColor = inputBorderColor,
                        disabledBorderColor = inputBorderColor.copy(alpha = 0.3f),
                        disabledTextColor = Color.Black.copy(alpha = 0.6f),
                        unfocusedTextColor = Color.Black,
                        focusedTextColor = Color.Black,
                    )
                )

                DropdownMenu(
                    expanded = expanded ,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier
                        .width(with(density) { textFieldWidth.toDp() })
                        .exposedDropdownSize(true),
                    offset = DpOffset(x = 0.dp, y = designTokens.spacing.horizontalSpacing),
                    properties = PopupProperties(
                        focusable = false, dismissOnBackPress = true, dismissOnClickOutside = true
                    ),
                    shape = RoundedCornerShape(designTokens.spacing.verticalItemSpacing),
                    containerColor = modalBackground,
                    border = BorderStroke(1.dp, inputBorderColor)
                ) {
                    types.forEach { item ->
                        val isSelected = item == selectedType
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = item.toSaleString(),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) loginButtonBackground else Color.Black
                                )
                            },
                            onClick = {
                                salesViewModel.onValueSaleChanged(
                                    field = SaleField.TYPE_UNIT, value = item
                                )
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
fun SubTotalSection(designTokens: DesignTokens, salesUIState: SalesUIState) {

    val subtotalValue = salesUIState.salesField.subtotal.value

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "Subtotal:", color = Color.Black, fontSize = designTokens.typography.bodyFontSize
        )
        Text(
            text = formatCordobas(subtotalValue),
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
    designTokens: DesignTokens,
    stockAvailable: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White, RoundedCornerShape(designTokens.spacing.verticalItemSpacing)
            ).border(
                1.dp, Color.LightGray, RoundedCornerShape(designTokens.spacing.verticalItemSpacing)
            ).padding(all = designTokens.spacing.verticalCardContentSpacing)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color.LightGray
            )

            PriceDesign(
                title = "Precio por cajilla:",
                price = packPrice,
                designTokens = designTokens
            )
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp),
                thickness = DividerDefaults.Thickness,
                color = Color.LightGray
            )
            PriceDesign(
                title = "Stock disponible:",
                price = stockAvailable,
                designTokens = designTokens
            )
        }
    }
}

@Composable
fun PriceDesign(
    title: String, price: String, designTokens: DesignTokens
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title, color = Color.Black, fontSize = designTokens.typography.bodyFontSize
        )
        Text(
            text = price,
            color = loginButtonBackground,
            fontWeight = FontWeight.Bold,
            fontSize = designTokens.typography.bodyFontSize
        )
    }
}