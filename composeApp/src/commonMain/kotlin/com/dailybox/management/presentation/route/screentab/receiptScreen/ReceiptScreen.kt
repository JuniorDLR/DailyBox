package com.dailybox.management.presentation.route.screentab.receiptScreen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.EmptyFilter
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.ReceiptUIState
import com.dailybox.management.presentation.route.screentab.receiptScreen.model.SelectedChipReceipt
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TabItemShared
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.calendar
import dailybox.composeapp.generated.resources.ic_calendar
import org.jetbrains.compose.resources.painterResource
import com.dailybox.management.util.ToastManager
import com.dailybox.management.util.ToastDurationType
import org.koin.compose.getKoin
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.saveable.rememberSaveable
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import com.dailybox.management.util.DateUtils


@Composable
fun ReceiptScreen(
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    receiptViewModel: ReceiptViewModel,
    toastManager: ToastManager = getKoin().get()
) {

    Box(modifier = Modifier.fillMaxSize()) {
        ReceiptBody(
            onBackClick = onBackClick,
            windowSizeClass = windowSizeClass,
            viewModel = receiptViewModel,
            toastManager = toastManager
        )
    }
}

@Composable
fun ReceiptBody(
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    viewModel: ReceiptViewModel,
    toastManager: ToastManager
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    var isAddFab by remember { mutableStateOf(value = false) }
    val receiptUIState by viewModel.receiptUIState.collectAsState()
    val selectedChip = receiptUIState.filterState.selectedChip
    val isAddSuccess = receiptUIState.formState.isAddSuccess


    LaunchedEffect(isAddSuccess) {
        if (isAddSuccess) {
            toastManager.showToast("Gasto Agregado Exitosamente", ToastDurationType.SHORT)
            isAddFab = false
            viewModel.resetAddSuccess()
        }
    }

    val listChip = listOf(
        TabItemShared(
            isSelected = selectedChip == SelectedChipReceipt.TODAY,
            textTab = "Hoy",
            onClick = { viewModel.selectedChip(chip = SelectedChipReceipt.TODAY) }
        ),
        TabItemShared(
            isSelected = selectedChip == SelectedChipReceipt.THIS_WEEK,
            textTab = "Esta Semana",
            onClick = { viewModel.selectedChip(chip = SelectedChipReceipt.THIS_WEEK) }
        ),
        TabItemShared(
            isSelected = selectedChip == SelectedChipReceipt.THIS_MONTH,
            textTab = "Este Mes",
            onClick = { viewModel.selectedChip(chip = SelectedChipReceipt.THIS_MONTH) }
        ),
        TabItemShared(
            isSelected = selectedChip == SelectedChipReceipt.ALL,
            textTab = "Todos",
            onClick = { viewModel.selectedChip(chip = SelectedChipReceipt.ALL) }
        ),

        )

    val lazyListState = rememberLazyListState()

    LaunchedEffect(receiptUIState.dataState.items.size) {
        snapshotFlow { 
            lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index 
        }
        .distinctUntilChanged()
        .collect { lastVisibleIndex ->
            val itemsCount = receiptUIState.dataState.items.size
            if (lastVisibleIndex == itemsCount && 
                !receiptUIState.dataState.endReached && 
                !receiptUIState.dataState.isLoading && 
                itemsCount > 0) {
                viewModel.loadNextItems()
            }
        }
    }

    HandledCustomScreen(
        title = "Historial de Gastos",
        listState = lazyListState,
        content = {
            if (receiptUIState.dataState.items.isEmpty() && !receiptUIState.dataState.isLoading) {
                item {
                    EmptyFilter(
                        title = "Aún no tienes gastos.",
                        designTokens = designTokens
                    )
                }
            } else {
                item {
                    ReceiptItemCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = "Total gastos",
                        primaryInfo = "$${receiptUIState.dataState.totalAmount}",
                        secondaryInfo = "${receiptUIState.dataState.items.size} gastos",
                        isHeader = true,
                        designTokens = designTokens,
                    )
                }

                items(items = receiptUIState.dataState.items, key = { it.id }) { expense ->
                    val date = expense.movementDate
                    val formattedDate = DateUtils.formatDateTimeSpanish(date)
                    ReceiptItemCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = expense.description,
                        primaryInfo = formattedDate,
                        secondaryInfo = "$${expense.expenseAmount}",
                        isHeader = false,
                        designTokens = designTokens,
                        onDoubleClick = {
                            viewModel.startEditing(expense)
                            isAddFab = true
                        }
                    )
                }

                if (receiptUIState.dataState.isLoading) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(designTokens.spacing.cardPadding),
                            contentAlignment = Alignment.Center
                        ) {
                            androidx.compose.material3.CircularProgressIndicator(
                                color = splashBackground
                            )
                        }
                    }
                }
            }
        },
        onBackClick = onBackClick,
        contentHeader = {
            FilterCustom(
                designTokens = designTokens,
                viewModel = viewModel,
                receiptUIState = receiptUIState
            )
            Spacer(modifier = Modifier.padding(vertical = designTokens.spacing.verticalCardContentSpacing))
            FilterChipReceipt(
                listChip = listChip,
                designTokens = designTokens
            )
        },
        designTokens = designTokens,
        showFloating = true,
        onAdd = {
            isAddFab = !isAddFab
            viewModel.clearError()
        }
    )

    if (isAddFab) {
        DialogReceipt(
            designTokens = designTokens,
            onDismissRequest = {
                isAddFab = !isAddFab
            },
            amount = receiptUIState.formState.fields.amount,
            onAmountChange = { viewModel.onAmountChange(it) },
            description = receiptUIState.formState.fields.description,
            onDescriptionChange = { viewModel.onDescriptionChange(it) },
            errorMessage = Pair(
                first = receiptUIState.formState.expenseAmountError,
                second = receiptUIState.formState.descriptionError
            ),
            onConfirm = {
                viewModel.addExpense()

            },
            onCancel = {
                isAddFab = !isAddFab
            },

            isEditing = receiptUIState.formState.fields.id != 0L,
            isLoading = false,
        )

    }

}

@Composable
fun FilterCustom(
    designTokens: DesignTokens,
    viewModel: ReceiptViewModel,
    receiptUIState: ReceiptUIState
) {
    val showCustomRange = receiptUIState.filterState.showCustomRange
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(
                space = designTokens.spacing.verticalCardContentSpacing
            )
        ) {

            PeriodoHeader(designTokens = designTokens)


            AnimatedVisibility(
                visible = !showCustomRange,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                PeriodoBox(
                    designTokens = designTokens,
                    onClick = { viewModel.changeFilterDate() }
                )
            }


            AnimatedVisibility(
                visible = showCustomRange,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                FilterDateCustom(
                    designTokens = designTokens,
                    onCancel = {
                        viewModel.changeFilterDate()
                    },
                    state = receiptUIState,
                    onStartDateChange = viewModel::onStartDateFilterChange,
                    onEndDateChange = viewModel::onEndDateFilterChange,
                    onApply = viewModel::applyCustomDateFilter
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ReceiptItemCard(
    modifier: Modifier = Modifier,
    title: String,
    primaryInfo: String,
    secondaryInfo: String,
    isHeader: Boolean = false,
    designTokens: DesignTokens,
    onClick: () -> Unit = {},
    onDoubleClick: () -> Unit = {}
) {

    val cardBackgroundColor: Color =
        if (isHeader) splashBackground.copy(alpha = 0.05f) else Color.White
    val cardBorderColor: Color = if (isHeader) splashBackground else Color.Gray.copy(alpha = 0.2f)
    val titleColor: Color = if (isHeader) splashBackground else Color.Black
    val titleFontWeight: FontWeight = if (isHeader) FontWeight.Medium else FontWeight.SemiBold
    val primaryInfoColor: Color = if (isHeader) splashBackground else Color.Gray
    val primaryInfoFontWeight: FontWeight = if (isHeader) FontWeight.Bold else FontWeight.Normal
    val primaryInfoFontSize =
        if (isHeader) designTokens.typography.headerTitleFontSize else designTokens.typography.textSmall
    val secondaryInfoColor: Color = splashBackground


    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(size = designTokens.components.shapeRoundedBox))
            .background(cardBackgroundColor)
            .border(
                border = BorderStroke(width = 1.dp, color = cardBorderColor),
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
            )
            .combinedClickable(
                onClick = onClick,
                onDoubleClick = onDoubleClick
            )
            .padding(all = designTokens.spacing.cardPadding)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = titleColor,
                    fontWeight = titleFontWeight,
                    fontSize = designTokens.typography.bodyFontSize,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = primaryInfo,
                    color = primaryInfoColor,
                    fontWeight = primaryInfoFontWeight,
                    fontSize = primaryInfoFontSize,
                )
            }


            if (isHeader) {
                Box(
                    modifier = Modifier
                        .background(
                            color = splashBackground.copy(alpha = 0.10f),
                            shape = RoundedCornerShape(8.dp)
                        )
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = secondaryInfo,
                        color = secondaryInfoColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = designTokens.typography.textSmall
                    )
                }
            } else {

                Text(
                    text = secondaryInfo,
                    color = secondaryInfoColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = designTokens.typography.bodyFontSize
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterDateCustom(
    designTokens: DesignTokens,
    onCancel: () -> Unit,
    state: ReceiptUIState,
    onStartDateChange: (String) -> Unit,
    onEndDateChange: (String) -> Unit,
    onApply: () -> Unit
) {
    var showDatePicker by rememberSaveable { mutableStateOf(value = false) }
    var showError by rememberSaveable { mutableStateOf(value = false) }
    var editingField by rememberSaveable { mutableStateOf<FilterReceiptField?>(null) }

    val customPickerColors = DatePickerDefaults.colors(
        containerColor = Color.White,
        titleContentColor = Color.Black,
        headlineContentColor = Color.Black,
        weekdayContentColor = Color.Gray,
        subheadContentColor = Color.Gray,
        navigationContentColor = Color.Black,
        yearContentColor = Color.Black,
        disabledYearContentColor = Color.LightGray,
        currentYearContentColor = Color.Black,
        selectedYearContentColor = Color.White,
        disabledSelectedYearContentColor = Color.LightGray,
        selectedYearContainerColor = splashBackground,
        disabledSelectedYearContainerColor = Color(0xFFE0E0E0),
        dayContentColor = Color.Black,
        disabledDayContentColor = Color.LightGray,
        selectedDayContentColor = Color.White,
        disabledSelectedDayContentColor = Color.LightGray,
        selectedDayContainerColor = splashBackground,
        disabledSelectedDayContainerColor = Color(0xFFE0E0E0),
        todayContentColor = splashBackground,
        todayDateBorderColor = splashBackground,
        dayInSelectionRangeContainerColor = splashBackground.copy(alpha = 0.12f),
        dayInSelectionRangeContentColor = splashBackground,
        dividerColor = Color(0xFFBDBDBD),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
        ) {
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.weight(weight = 1f),
                    value = state.filterState.startDate,
                    text = "Fecha inicio",
                    placeholder = "dd/mm/aaaa",
                    onValueChange = {},
                    isLoading = false,
                    warningError = null,
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
                    designTokens = designTokens,
                    onClick = {
                        editingField = FilterReceiptField.START_DATE
                        showDatePicker = true
                    },
                    isFilterMovement = true
                )
            )
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.weight(weight = 1f),
                    value = state.filterState.endDate,
                    text = "Fecha fin",
                    placeholder = "dd/mm/aaaa",
                    onValueChange = {},
                    isLoading = false,
                    warningError = null,
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
                    designTokens = designTokens,
                    onClick = {
                        editingField = FilterReceiptField.END_DATE
                        showDatePicker = true
                    },
                    isFilterMovement = true
                )
            )
        }

        state.filterState.error?.let {
            Text(
                text = it,
                color = Color.Red,
                fontSize = designTokens.typography.textSmall,
                modifier = Modifier.padding(start = 4.dp)
            )
        }

        ButtonReceipt(
            onCancel = onCancel,
            onConfirm = onApply,
            designTokens = designTokens
        )


    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return true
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
                            when (editingField) {
                                FilterReceiptField.START_DATE -> onStartDateChange(formattedDate)
                                FilterReceiptField.END_DATE -> onEndDateChange(formattedDate)
                                null -> {}
                            }
                            showDatePicker = false
                            showError = false
                        } else {
                            showDatePicker = false
                        }
                    }
                ) {
                    Text(
                        text = "Seleccionar", color = splashBackground,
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


@Composable
fun ButtonReceipt(
    onCancel: () -> Unit,
    onConfirm: () -> Unit,
    designTokens: DesignTokens,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically
    ) {
        OutlinedButton(
            onClick = onCancel,
            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox),
            border = BorderStroke(width = 1.dp, Color.Gray.copy(alpha = 0.5f)),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = Color.White,
                contentColor = Color.Gray
            )
        ) {
            Text(text = "Cancelar", fontWeight = FontWeight.SemiBold)
        }

        Spacer(modifier = Modifier.width(designTokens.spacing.horizontalSpacing))

        Button(
            onClick = onConfirm,
            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox),
            colors = ButtonDefaults.buttonColors(
                containerColor = splashBackground,
                contentColor = Color.White
            )
        ) {
            Text(text = "Aplicar Cambios", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PeriodoHeader(designTokens: DesignTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    color = splashBackground.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                )
                .padding(all = designTokens.spacing.contentSpacing)
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.calendar),
                contentDescription = "Calendario",
                colorFilter = ColorFilter.tint(color = splashBackground),
                modifier = Modifier.size(size = designTokens.components.iconItemSize)
            )
        }
        Spacer(modifier = Modifier.width(width = 8.dp))
        Text(
            text = "Período personalizado",
            fontSize = designTokens.typography.headerTitleFontSize,
            fontWeight = FontWeight.SemiBold,
            color = Color.Black,
            fontFamily = FontFamily.SansSerif
        )
    }
}

@Composable
fun PeriodoBox(
    designTokens: DesignTokens,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
            )
            .border(
                width = 1.dp,
                color = Color.Gray.copy(alpha = 0.2f),
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
            )
            .padding(all = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "Seleccionar período",
            fontSize = designTokens.typography.bodyFontSize,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal,
            color = Color.Black
        )
    }
}

@Composable
fun FilterChipReceipt(
    listChip: List<TabItemShared>,
    designTokens: DesignTokens
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(items = listChip, key = { it.textTab }) {
            ChipDesign(
                selected = it.isSelected,
                label = it.textTab,
                onClick = it.onClick,
                leadingIcon = it.iconTab,
                designTokens = designTokens
            )
        }
    }
}

@Composable
fun DialogReceipt(
    designTokens: DesignTokens,
    onDismissRequest: () -> Unit,
    amount: String,
    onAmountChange: (String) -> Unit,
    description: String,
    onDescriptionChange: (String) -> Unit,
    errorMessage: Pair<String?, String?>? = null,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    isLoading: Boolean = false,
    isEditing: Boolean = false
) {
    Dialog(
        onDismissRequest = onDismissRequest, properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = designTokens.spacing.dialogPadding)
                .fillMaxWidth()
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
                )
                .padding(all = designTokens.spacing.dialogPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEditing) "Editar Gasto" else "Agregar Gasto",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(weight = 1f)
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar Diálogo",
                        tint = Color.Gray
                    )
                }
            }

            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = amount,
                    text = "Monto",
                    placeholder = "0.00",
                    onValueChange = onAmountChange,
                    keyboardType = KeyboardType.Decimal,
                    isLoading = isLoading,
                    warningError = errorMessage?.first,
                    designTokens = designTokens
                )
            )

            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = description,
                    text = "Descripción",
                    placeholder = "Ej: Pan, frijoles....",
                    onValueChange = onDescriptionChange,
                    isLoading = isLoading,
                    warningError = errorMessage?.second,
                    designTokens = designTokens
                )
            )

            SectionButton(
                onCancel = onCancel,
                onConfirm = onConfirm,
                isLoading = isLoading,
                designTokens = designTokens,
                isTwoButton = false,
                buttonText = if (isEditing) "Guardar Cambios" else "Aplicar Cambios"
            )
        }

    }

}

private enum class FilterReceiptField {
    START_DATE, END_DATE
}

private fun formatMillisToSpanish(millis: Long?): String? {
    if (millis == null) return null
    val date = Instant.fromEpochMilliseconds(millis)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    return "${date.dayOfMonth.toString().padStart(2, '0')}/" +
            "${date.monthNumber.toString().padStart(2, '0')}/" +
            "${date.year}"
}

private fun formatMillisToMonthYear(millis: Long?): String? {
    if (millis == null) return null
    val date = Instant.fromEpochMilliseconds(millis)
        .toLocalDateTime(TimeZone.currentSystemDefault()).date
    return "${date.monthNumber.toString().padStart(2, '0')}/${date.year}"
}