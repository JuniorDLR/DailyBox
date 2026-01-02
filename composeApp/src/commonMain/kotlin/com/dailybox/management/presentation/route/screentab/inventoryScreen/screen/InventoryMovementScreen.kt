package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.ListItem
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.domain.inventory.model.InventoryMovementUI
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ChipMovement
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.FilterMovementField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.MovementUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.MovementTypeFilter
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.UiState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.DropdownSearchBar
import com.dailybox.management.presentation.route.shared.SearchCustomShared
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.SharedSearchBar
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.calendar
import dailybox.composeapp.generated.resources.ic_filter
import dailybox.composeapp.generated.resources.ic_inbox_empty
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.painterResource
import com.dailybox.management.domain.inventory.model.MovementConstants
import com.dailybox.management.util.DateUtils
import kotlin.collections.listOf
import kotlin.math.abs

@Composable
fun InventoryMovementScreen(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass
) {
    Box(
        modifier = Modifier,
        contentAlignment = Alignment.Center
    ) {
        InventoryMovementBody(
            windowSizeClass = windowSizeClass,
            onBackClick = onBackClick,
            inventoryViewModel = inventoryViewModel
        )
    }
}

@Composable
fun InventoryMovementBody(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass
) {

    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()
    val movementListState = rememberLazyListState()


    LaunchedEffect(movementListState) {
        snapshotFlow { movementListState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val uiState = inventoryUIState.movementUiState
                index != -1 && index >= uiState.items.size - 5 && !uiState.endReached && !uiState.isLoading
            }
            .collect {
                inventoryViewModel.loadNextMovements()
            }
    }

    val filteredProducts by inventoryViewModel.filteredProducts.collectAsState()
    val filteredCount by inventoryViewModel.filteredCount.collectAsState()

    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)

    HandledCustomScreen(
        title = "Movimientos de Inventario",
        listState = movementListState,
        content = {
            item {
                RecordMovement(
                    filteredProducts = filteredProducts,
                    filteredCount = filteredCount,
                    designTokens = designTokens,
                    inventoryUIState = inventoryUIState,
                    inventoryViewModel = inventoryViewModel
                )
            }

            val movementState = inventoryUIState.movementUiState
            when (movementState.uiState) {
                UiState.LOADING -> {
                    item { LoadingContent() }
                }

                UiState.EMPTY -> {
                    item {
                        EmptyContent(
                            designTokens = designTokens,
                            title = "No hay movimientos registrados aún."
                        )
                    }
                }

                UiState.ERROR -> {
                    item {
                        ErrorContent(
                            title = "Ocurrió un error al cargar los movimientos.",
                            designTokens = designTokens
                        )
                    }
                }

                UiState.SUCCESS -> {
                    items(items = movementState.items) { model ->
                        MovementCard(
                            designTokens = designTokens,
                            model = model
                        )
                    }
                    
                    if (movementState.isLoading) {
                        item {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(modifier = Modifier.size(24.dp))
                            }
                        }
                    }
                }
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens,
    )
}


@Composable
fun RecordMovement(
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    filteredCount: Int,
    filteredProducts: List<ProductWithUnits>,
) {

    var showDialog by rememberSaveable { mutableStateOf(value = false) }
    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth(),
        designTokens = designTokens,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                Column(modifier = Modifier.weight(weight = 1f)) {
                    Text(
                        text = "Historial de Movimientos",
                        fontSize = designTokens.typography.headerTitleFontSize,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "Mostrando $filteredCount movimientos",
                        fontSize = designTokens.typography.supportingContentFontSize,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                IconButton(onClick = {
                    showDialog = !showDialog
                }) {
                    Image(
                        painter = painterResource(resource = Res.drawable.ic_filter),
                        contentDescription = "Filtro",
                        colorFilter = ColorFilter.tint(color = loginButtonBackground),
                        modifier = Modifier.size(size = designTokens.components.iconCardSize)
                    )
                }

            }
            SharedSearchBar(
                placeholder = "Buscar por producto,descripcion o cantidad...",
                query = inventoryUIState.movementUiState.movementFields.searchMovement,
                onQueryChange = { newValue ->
                    inventoryViewModel.onFieldValueSearchMovementChanged(newValue)
                },
                designTokens = designTokens
            )
            FilterOption(
                inventoryUIState = inventoryUIState,
                inventoryViewModel = inventoryViewModel,
                designTokens = designTokens
            )


        }

    }

    if (showDialog) {
        DialogMovement(
            filteredProducts = filteredProducts,
            inventoryUIState = inventoryUIState,
            inventoryViewModel = inventoryViewModel,
            designTokens = designTokens,
            onDismissRequest = {
                showDialog = false
            })
    }
}

@Composable
fun DialogMovement(
    onDismissRequest: () -> Unit,
    designTokens: DesignTokens,
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel,
    filteredProducts: List<ProductWithUnits>
) {
    val isLoading = inventoryUIState.movementUiState.processState == ProcessState.Loading

    val movementTypeFilters = listOf(
        MovementTypeFilter(
            name = "Todo",
            isSelected = true,
            onTab = ChipMovement.ALL
        ),
        MovementTypeFilter(
            name = MovementConstants.MOVEMENT_TYPE_SALE,
            isSelected = false,
            onTab = ChipMovement.SALES
        ),
        MovementTypeFilter(
            name = MovementConstants.MOVEMENT_TYPE_PURCHASE,
            isSelected = false,
            onTab = ChipMovement.PURCHASE
        ),
        MovementTypeFilter(
            name = MovementConstants.MOVEMENT_TYPE_ADJUST,
            isSelected = false,
            onTab = ChipMovement.ADJUST
        ),
    )

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.screenPadding)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
                )

        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(state = rememberScrollState())
                    .padding(all = designTokens.spacing.screenPadding),
                verticalArrangement = Arrangement.spacedBy(designTokens.spacing.dialogSpacing),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HeaderMovement(onClick = onDismissRequest)
                SectionDate(
                    movementUIState = inventoryUIState.movementUiState,
                    designTokens = designTokens,
                    inventoryViewModel = inventoryViewModel
                )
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
                                inventoryViewModel.onFieldSearchChange(
                                    name = displayName,
                                    isClick = true
                                )
                            },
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
                SearchCustomShared(
                    title = "Tipo de Movimiento",
                    designTokens = designTokens,
                    isFilterRealTime = true,
                    customizableSearchBar = {
                        movementTypeFilters.forEach { item ->

                            val isSelected =
                                inventoryUIState.movementUiState.movementFields.movementTypeFilter.onTab == item.onTab
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                RadioButton(
                                    selected = isSelected,
                                    onClick = {
                                        inventoryViewModel.onRadioTab(item.onTab)
                                    },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = splashBackground,
                                        unselectedColor = Color.Gray
                                    )
                                )
                                Text(text = item.name)
                            }
                        }
                    }
                )
                SectionButton(
                    onCancel = onDismissRequest,
                    designTokens = designTokens,
                    buttonText = "Aplicar",
                    onConfirm = {
                        inventoryViewModel.applyFilter {
                            onDismissRequest()
                        }
                    }

                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionDate(
    designTokens: DesignTokens,
    movementUIState: MovementUIState,
    inventoryViewModel: InventoryViewModel
) {
    var showDatePicker by rememberSaveable { mutableStateOf(value = false) }
    var showError by rememberSaveable { mutableStateOf(value = false) }
    var editingField by rememberSaveable { mutableStateOf<FilterMovementField?>(null) }

    val customPickerColors = DatePickerDefaults.colors(
        containerColor = Color.White,
        titleContentColor = Color.Black,
        headlineContentColor = Color.Black,
        weekdayContentColor = Color.Gray, // Color de las etiquetas de los días de la semana (L, M, X...)
        subheadContentColor = Color.Gray, // Texto secundario (subtítulos o textos de soporte)
        navigationContentColor = Color.Black, // Color de los iconos/navegación (anter./sig.)
        yearContentColor = Color.Black, // Color del texto de los años en la vista de años
        disabledYearContentColor = Color.LightGray, // Año mostrado pero no seleccionable
        currentYearContentColor = Color.Black, // Color para resaltar el año actual
        selectedYearContentColor = Color.White, // Color del texto del año seleccionado
        disabledSelectedYearContentColor = Color.LightGray, // Texto del año seleccionado si está deshabilitado
        selectedYearContainerColor = splashBackground, // Fondo/contorno del año seleccionado
        disabledSelectedYearContainerColor = Color(0xFFE0E0E0), // Fondo del año seleccionado cuando está deshabilitado
        dayContentColor = Color.Black, // Color por defecto de los números de día
        disabledDayContentColor = Color.LightGray, // Días no seleccionables
        selectedDayContentColor = Color.White, // Número del día seleccionado
        disabledSelectedDayContentColor = Color.LightGray, // Número del día seleccionado si está deshabilitado
        selectedDayContainerColor = splashBackground, // Fondo/círculo del día seleccionado
        disabledSelectedDayContainerColor = Color(0xFFE0E0E0), // Fondo del día seleccionado deshabilitado
        todayContentColor = splashBackground, // Color del número del día de hoy (para destacarlo)
        todayDateBorderColor = splashBackground, // Color del borde alrededor del día actual
        dayInSelectionRangeContainerColor = splashBackground.copy(alpha = 0.12f), // Fondo para días dentro de un rango (range selection)
        dayInSelectionRangeContentColor = splashBackground, // Texto para días dentro del rango
        dividerColor = Color(0xFFBDBDBD), // Color de separadores/divisores internos
        //dateTextFieldColors =  // Colores usados por el TextField para introducir la fecha
    )



    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
    ) {
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = movementUIState.movementFields.fromDate,
                text = "Desde",
                placeholder = "dd/mm/aaaa",
                isLoading = false,
                isFilterMovement = true,
                warningError = null,
                trailingIcon = painterResource(resource = Res.drawable.calendar),
                designTokens = designTokens,
                onValueChange = {},
                onClick = {
                    editingField = FilterMovementField.FROM_DATE
                    showDatePicker = true

                }
            )
        )
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = movementUIState.movementFields.toDate,
                text = "Hasta",
                placeholder = "dd/mm/aaaa",
                isFilterMovement = true,
                warningError = null,
                trailingIcon = painterResource(resource = Res.drawable.calendar),
                designTokens = designTokens,
                onValueChange = {},
                onClick = {
                    editingField = FilterMovementField.TO_DATE
                    showDatePicker = true
                },
            )
        )
    }

    if (showDatePicker) {

        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val date = Instant.fromEpochMilliseconds(utcTimeMillis)
                        .toLocalDateTime(TimeZone.currentSystemDefault()).date
                    return validateDate(date)
                }
            }
        )

        DatePickerDialog(
            properties = DialogProperties(
                dismissOnBackPress = false,
                dismissOnClickOutside = false,
                usePlatformDefaultWidth = false
            ),
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val selectedMillis = datePickerState.selectedDateMillis
                        val formattedDate = DateUtils.formatMillisToSpanish(selectedMillis)
                        if (formattedDate != null && editingField != null) {
                            inventoryViewModel.onFieldValueFilterChange(
                                newValue = formattedDate,
                                fieldMovement = editingField!!
                            )
                            showDatePicker = false
                            showError = false
                        } else {
                            showDatePicker = false
                        }
                    }

                ) {
                    Text(
                        text = "seleccionar", color = splashBackground,
                        fontWeight = FontWeight.Normal,
                        fontSize = designTokens.typography.bodyFontSize,
                        fontFamily = FontFamily.SansSerif,
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(
                        text = "Cancelar",
                        color = Color.Black,
                        fontWeight = FontWeight.Normal,
                        fontSize = designTokens.typography.bodyFontSize,
                        fontFamily = FontFamily.SansSerif,
                    )
                }
            },
            colors = customPickerColors
        ) {

            Column(
                modifier = Modifier.padding(all = designTokens.spacing.contentSpacing),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
            ) {

                DatePicker(
                    title = null,
                    dateFormatter = object : DatePickerFormatter {
                        override fun formatDate(
                            dateMillis: Long?,
                            locale: CalendarLocale,
                            forContentDescription: Boolean
                        ): String? {
                            return DateUtils.formatMillisToSpanish(dateMillis)
                        }

                        override fun formatMonthYear(
                            monthMillis: Long?,
                            locale: CalendarLocale
                        ): String? {
                            return DateUtils.formatMillisToMonthYear(monthMillis)
                        }
                    },
                    state = datePickerState,
                    headline = {
                        Text(
                            text = "Selecciona una fecha o escríbela",
                            fontWeight = FontWeight.Medium,
                            fontSize = designTokens.typography.bodyFontSize,
                            fontFamily = FontFamily.SansSerif,
                            color = Color.Black
                        )
                    },
                    modifier = Modifier,
                    colors = customPickerColors
                )

                if (showError) {
                    Text(
                        text = "La fecha seleccionada no es válida. Por favor elige una fecha correcta.",
                        color = Color.Red,
                        fontSize = designTokens.typography.textSmall,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }

        }
    }
}


private fun validateDate(date: LocalDate): Boolean {
    val today = DateUtils.now().date
    return date >= today
}

@Composable
fun HeaderMovement(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Filtros de Movimientos",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.weight(weight = 1f)
        )

        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Cerrar",
            tint = Color.Gray,
            modifier = Modifier.size(size = 30.dp).clickable(onClick = onClick)
        )
    }
}

@Composable
fun FilterOption(
    inventoryUIState: InventoryUIState,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ChipDesign(
            selected = inventoryUIState.movementUiState.selectedChipMovement == ChipMovement.ALL,
            label = "Todos",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.ALL)
            },
        )
        ChipDesign(
            selected = inventoryUIState.movementUiState.selectedChipMovement == ChipMovement.SALES,
            label = "Ventas",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.SALES)
            },
        )
        ChipDesign(
            selected = inventoryUIState.movementUiState.selectedChipMovement == ChipMovement.PURCHASE,
            label = "Compras",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.PURCHASE)
            },
        )
        ChipDesign(
            selected = inventoryUIState.movementUiState.selectedChipMovement == ChipMovement.ADJUST,
            label = "Ajustes",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.ADJUST)
            },
        )
    }

}

@Composable
fun MovementCard(
    designTokens: DesignTokens,
    model: InventoryMovementUI
) {

    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(space = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            ProductAndUnit(
                designTokens = designTokens,
                model = model
            )
            DetailUnitAndDate(
                designTokens = designTokens,
                model = model
            )
        }
    }
}

@Composable
fun DetailUnitAndDate(
    designTokens: DesignTokens,
    model: InventoryMovementUI
) {

    val date = model.movementDate
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(weight = 1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)) {
                Text(
                    text = model.movementType,
                    fontSize = designTokens.typography.bodyFontSize,
                    color = Color.Gray,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "•",
                    fontSize = designTokens.typography.bodyFontSize,
                    color = Color.Gray,
                )
                Text(
                    text = model.description,
                    fontSize = designTokens.typography.textSmall,
                    color = Color.Gray,
                    fontFamily = FontFamily.SansSerif,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

            }
        }
        Text(
            text = DateUtils.formatDateTimeSpanish(date),
            fontWeight = FontWeight.Normal,
            fontSize = designTokens.typography.textSmall,
            color = Color.Gray,
            fontFamily = FontFamily.SansSerif
        )
    }
}


@Composable
fun ProductAndUnit(designTokens: DesignTokens, model: InventoryMovementUI) {

    val amount = when (model.movementType) {
        MovementConstants.MOVEMENT_TYPE_PURCHASE -> Pair(first = "+${model.amount} Unidades", second = splashBackground)
        MovementConstants.MOVEMENT_TYPE_ADJUST -> {
            val sign = if (model.amount >= 0) "+" else "-"
            val color = if (model.amount >= 0) splashBackground else Color.Red
            Pair(first = "$sign${abs(model.amount)} Unidades", second = color)
        }

        MovementConstants.MOVEMENT_TYPE_SALE -> {
            if (model.amount < 0) {
                Pair(first = "+${abs(model.amount)} Unidades", second = splashBackground)
            } else {
                Pair(first = "-${model.amount} Unidades", second = Color.Red)
            }
        }
        else -> Pair(first = "${model.amount} Unidades", second = splashBackground)
    }



    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(weight = 1f),
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
        ) {
            val name = "${model.productName} ${model.productMeasure}"
            Text(
                text = name.uppercase(),
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = Color.Black,
                fontFamily = FontFamily.SansSerif
            )
            if (model.saleId != null) {
                Box(
                    modifier = Modifier
                        .background(
                            color = Color(0xFFE0E0E0),
                            shape = RoundedCornerShape(size = 5.dp)
                        ).padding(horizontal = 5.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "Venta #${model.saleId}",
                        fontSize = designTokens.typography.textSmall,
                        color = Color(0xFF757575),
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                }
            }
        }
        Box {
            Text(
                text = amount.first,
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = amount.second,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
fun EmptyFilter(
    title: String,
    designTokens: DesignTokens
) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.dialogPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.ic_inbox_empty),
                contentDescription = "Vacio",
                modifier = Modifier.size(size = designTokens.components.iconCardSize),
                colorFilter = ColorFilter.tint(color = Color.Gray)
            )
            Spacer(modifier = Modifier.height(height = designTokens.spacing.dialogItemPaddingVertical))
            Text(
                text = title,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            )
        }
    }

}