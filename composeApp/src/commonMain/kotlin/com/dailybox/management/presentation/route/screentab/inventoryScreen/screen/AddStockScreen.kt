package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.model.AdjustStockRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.StockField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.DropdownSearchBar
import com.dailybox.management.presentation.route.shared.SearchCustomShared
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.backgroundDateContainer
import com.dailybox.management.presentation.theme.backgroundIconDate
import com.dailybox.management.presentation.theme.backgroundIconStock
import com.dailybox.management.presentation.theme.backgroundIconType
import com.dailybox.management.presentation.theme.backgroundStockContainer
import com.dailybox.management.presentation.theme.backgroundTypeContainer
import com.dailybox.management.presentation.theme.borderDateContainer
import com.dailybox.management.presentation.theme.borderStockContainer
import com.dailybox.management.presentation.theme.borderTypeContainer
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.iconDate
import com.dailybox.management.presentation.theme.iconStock
import com.dailybox.management.presentation.theme.iconType
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.textDateAccent
import com.dailybox.management.presentation.theme.textStockAccent
import com.dailybox.management.util.ToastDurationType
import com.dailybox.management.util.ToastManager
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.calendar
import dailybox.composeapp.generated.resources.ic_cart
import dailybox.composeapp.generated.resources.stacked
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.getKoin
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun AddStockScreen(
    toastManager: ToastManager = getKoin().get(),
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    idStock: AdjustStockRoute? = null
) {
    Box(modifier = Modifier) {
        AddStockBody(
            windowSizeClass = windowSizeClass,
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick,
            toastManager = toastManager,
            idStock = idStock
        )
    }
}

@Composable
fun AddStockBody(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass,
    idStock: AdjustStockRoute?,
    toastManager: ToastManager
) {
    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()
    val filteredProducts by inventoryViewModel.filteredProducts.collectAsState()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val stockAvailable = inventoryUIState.stockUiState.stockAvailable
    val isUpdate = inventoryUIState.stockUiState.isUpdate
    val isActionSuccessful = inventoryUIState.stockUiState.isActionSuccessful


    LaunchedEffect(isUpdate, idStock) {

        if (isUpdate && idStock != null) {
            inventoryViewModel.restoreToField(
                idInventory = idStock.idStock,
                field = HandleProcessField.STOCK
            )
        }
    }


    HandledCustomScreen(
        title = if (isUpdate) "Editar stock" else "Agregar stock",
        content = {
            item {
                CardStockDesign(
                    onBackClick = onBackClick,
                    filteredProducts = filteredProducts,
                    inventoryViewModel = inventoryViewModel,
                    inventoryUIState = inventoryUIState,
                    designTokens = designTokens,
                    stockAvailable = stockAvailable
                )
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens,
    )

    if (isActionSuccessful) {
        toastManager.showToast(
            message = if (isUpdate && idStock != null) "Stock actualizado" else "Stock agregado",
            toastDurationType = ToastDurationType.SHORT
        )
    }
}

@Composable
fun CardStockDesign(
    designTokens: DesignTokens,
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel,
    filteredProducts: List<ProductWithUnits>,
    onBackClick: () -> Unit,
    stockAvailable: Int
) {
    val isLoading = inventoryUIState.stockUiState.processState == ProcessState.Loading
    val isUpdate = inventoryUIState.stockUiState.isUpdate
    val buttonText = if (isUpdate) "Editar Stock" else "Guardar Stock"
    val roundedCornerShape =
        RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)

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
                .padding(all = designTokens.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            SearchCustomShared(
                title = "Producto",
                designTokens = designTokens,
                isFilterRealTime = true,
                customizableSearchBar = {
                    DropdownSearchBar(
                        isReadOnly = inventoryUIState.stockUiState.isUpdate,
                        query = inventoryUIState.stockUiState.onResultClick,
                        onQueryChange = { newQuery ->
                            inventoryViewModel.onFieldSearchChange(name = newQuery)
                        },
                        searchResults = filteredProducts,
                        onResultClick = { result ->
                            val displayName = "${result.product.name} ${result.product.measure}"
                            inventoryViewModel.onFieldSearchChange(name = displayName, isClick = true)
                        }
                        ,
                        onClearClick = {
                            inventoryViewModel.onFieldSearchChange(name = "")
                        },
                        designTokens = designTokens,
                        warningError = inventoryUIState.stockUiState.stockFields.idProductError,
                        isLoading = isLoading,
                        placeholder = "Buscar producto...",
                        itemContent = { result ->
                            val name = "${result.product.name} ${result.product.measure}"
                            ListItem(headlineContent = { Text(name) })
                        },
                    )
                }
            )
            SectionStockAndMovements(
                stockAvailable = stockAvailable,
                inventoryUIState = inventoryUIState,
                designTokens = designTokens
            )

            MovementType(
                isUpdate = inventoryUIState.stockUiState.isUpdate,
                designTokens = designTokens
            )

            if (isUpdate) {
                MovementDescription(
                    isLoading = isLoading,
                    inventoryUIState = inventoryUIState,
                    inventoryViewModel = inventoryViewModel,
                    designTokens = designTokens
                )
            }

            SectionAmountCase(
                isLoading = isLoading,
                inventoryUIState = inventoryUIState,
                inventoryViewModel = inventoryViewModel,
                designTokens = designTokens
            )
            TotalPrice(
                isLoading = isLoading,
                inventoryUIState = inventoryUIState,
                inventoryViewModel = inventoryViewModel,
                designTokens = designTokens,
                onBackClick = onBackClick
            )
            SectionButton(
                isTwoButton = false,
                isLoading = isLoading,
                designTokens = designTokens,
                buttonText = buttonText,
                onConfirm = {
                    inventoryViewModel.upsertStock(
                        onSuccess = {
                            inventoryViewModel.setFieldNull(tab = TabField.STOCK)
                            onBackClick()
                        }
                    )
                }
            )
        }
    }

}

@Composable
fun MovementDescription(
    designTokens: DesignTokens,
    isLoading: Boolean,
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel
) {
    CustomOutlinedTextField(
        textFieldData = TextFieldData(
            modifier = Modifier.fillMaxWidth(),
            isDescription = true,
            value = inventoryUIState.stockUiState.stockFields.adjustDescription,
            text = "Descripción",
            placeholder = "Explique el motivo del ajuste...",
            isLoading = isLoading,
            warningError = inventoryUIState.stockUiState.stockFields.adjustDescriptionError,
            designTokens = designTokens,
            onValueChange = { newValue ->
                inventoryViewModel.onFieldValueStockChanged(
                    field = StockField.DESCRIPTION,
                    value = newValue
                )
            },
        )
    )
}


@Composable
fun TotalPrice(
    designTokens: DesignTokens,
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel,
    isLoading: Boolean,
    onBackClick: () -> Unit
) {


    CustomOutlinedTextField(
        textFieldData = TextFieldData(
            modifier = Modifier.fillMaxWidth(),
            value = inventoryUIState.stockUiState.stockFields.totalPurchasePrice,
            text = "Precio compra total ($)",
            placeholder = "0.00",
            isLoading = isLoading,
            warningError = inventoryUIState.stockUiState.stockFields.totalPurchasePriceError,
            designTokens = designTokens,
            keyboardType = KeyboardType.Decimal,
            isDone = true,
            imeAction = ImeAction.Done,
            onClick = {
                inventoryViewModel.upsertStock(
                    onSuccess = {
                        inventoryViewModel.setFieldNull(tab = TabField.STOCK)
                        onBackClick()
                    }
                )
            },
            onValueChange = {
                inventoryViewModel.onFieldValueStockChanged(
                    field = StockField.TOTAL_PURCHASE,
                    value = it
                )
            },
        )
    )
}

@Composable
fun SectionAmountCase(
    designTokens: DesignTokens,
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel,
    isLoading: Boolean
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.contentSpacing)
    ) {
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = inventoryUIState.stockUiState.stockFields.quantityUnitPerBox,
                text = "Cantidad comprada",
                placeholder = "Ej: 5",
                isLoading = isLoading,
                warningError = inventoryUIState.stockUiState.stockFields.quantityUnitPerBoxError,
                designTokens = designTokens,
                keyboardType = KeyboardType.Number,
                onValueChange = { newValue ->
                    inventoryViewModel.onFieldValueStockChanged(
                        field = StockField.AMOUNT_PURCHASE,
                        value = newValue
                    )
                },
            )
        )
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Unidad comprada",
                placeholder = "Cajilla",
                onValueChange = {},
                isLoading = false,
                readOnly = true,
                warningError = null,
                designTokens = designTokens
            )
        )

    }
}

@Composable
fun SectionStockAndMovements(
    stockAvailable: Int,
    designTokens: DesignTokens,
    inventoryUIState: InventoryUIState
) {
    val date = Clock.System.now()
        .toLocalDateTime(TimeZone.currentSystemDefault()).date


    val dateFormat = "${date.dayOfMonth.toString().padStart(2, '0')}/" +
            "${date.monthNumber.toString().padStart(2, '0')}/" +
            "${date.year}"

    val description = when {
        inventoryUIState.stockUiState.onResultClick.isBlank() -> "Esperando producto..."
        else -> stockAvailable
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
            )

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.contentSpacing),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.Start
        ) {
            SectionSM(
                title = "Stock Disponible",
                description = description,
                lastItem = "Unidades",
                painter = painterResource(resource = Res.drawable.stacked),
                textColor = textStockAccent,
                iconTint = iconStock,
                backgroundIcon = backgroundIconStock,
                backgroundContainer = backgroundStockContainer,
                borderContainer = borderStockContainer,
                designTokens = designTokens,
            )
            SectionSM(
                title = "Fecha de movimiento",
                description = dateFormat,
                lastItem = if (inventoryUIState.stockUiState.isUpdate) null else "Hoy",
                painter = painterResource(resource = Res.drawable.calendar),
                textColor = textDateAccent,
                iconTint = iconDate,
                backgroundIcon = backgroundIconDate,
                backgroundContainer = backgroundDateContainer,
                borderContainer = borderDateContainer,
                designTokens = designTokens
            )


        }
    }
}

@Composable
fun MovementType(designTokens: DesignTokens, isUpdate: Boolean) {
    if (!isUpdate) {
        SectionSM(
            title = "Tipo",
            description = "Compra a Proveedor",
            lastItem = null,
            painter = painterResource(resource = Res.drawable.ic_cart),
            textColor = Color.Transparent,
            iconTint = iconType,
            backgroundIcon = backgroundIconType,
            backgroundContainer = backgroundTypeContainer,
            borderContainer = borderTypeContainer,
            designTokens = designTokens,
        )
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = appBackgroundColor,
                    shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
                )
                .border(
                    width = 1.dp,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
                )
                .padding(all = designTokens.spacing.screenPadding)

        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = "Tipo de movimiento: ",
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontFamily = FontFamily.SansSerif
                )
                Spacer(modifier = Modifier.width(width = 5.dp))
                Text(
                    text = "Ajuste (Automático)",
                    color = loginButtonBackground,
                    fontWeight = FontWeight.Bold,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontFamily = FontFamily.SansSerif
                )

            }

        }
    }
}

@Composable
fun SectionSM(
    title: String,
    description: Any,
    lastItem: String?,
    painter: Painter,
    textColor: Color,
    iconTint: Color,
    backgroundIcon: Color,
    backgroundContainer: Color,
    borderContainer: Color,
    designTokens: DesignTokens,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundContainer,
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            )
            .border(
                width = 1.dp,
                color = borderContainer,
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            )

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.contentSpacing),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalItemSpacing)
        ) {
            IconDesign(
                backgroundIcon = backgroundIcon,
                painter = painter,
                iconTint = iconTint,
                designTokens = designTokens
            )

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = description.toString(),
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium,
                    fontSize = designTokens.typography.supportingContentFontSize,
                    fontFamily = FontFamily.SansSerif
                )
            }

            if (lastItem != null) {
                Box(
                    modifier = Modifier
                        .background(
                            color = backgroundIcon,
                            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                        )
                        .padding(all = designTokens.spacing.contentSpacing),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = lastItem,
                        color = textColor,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = designTokens.typography.supportingContentFontSize
                    )
                }
            }
        }
    }
}

@Composable
fun IconDesign(
    backgroundIcon: Color,
    painter: Painter,
    iconTint: Color,
    designTokens: DesignTokens
) {
    Box(
        modifier = Modifier.size(size = designTokens.components.sizeBox)
            .background(
                color = backgroundIcon,
                shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing)
            )
            .padding(all = designTokens.spacing.contentSpacing),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = "Stock",
            tint = iconTint,
            modifier = Modifier.size(size = designTokens.components.dashboardIconSize)
        )
    }
}

