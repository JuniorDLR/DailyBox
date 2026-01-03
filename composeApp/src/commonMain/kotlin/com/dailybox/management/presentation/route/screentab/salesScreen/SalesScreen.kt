package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CalendarLocale
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerFormatter
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.util.DateUtils
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.presentation.route.screentab.salesScreen.model.FilterSaleField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SelectedChipSales
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SaleField
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.TabItemShared
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesUIState
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_all
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_contado
import dailybox.composeapp.generated.resources.ic_credit_card
import org.jetbrains.compose.resources.painterResource


@Composable
fun SalesScreen(
    salesViewModel: SalesViewModel,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    mainViewModel: MainViewModel,
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)

    Box(modifier = modifier) {
        SalesBody(
            designTokens = designTokens,
            salesViewModel = salesViewModel,
            mainViewModel = mainViewModel
        )
    }
}

@Composable
fun SalesBody(
    designTokens: DesignTokens,
    salesViewModel: SalesViewModel,
    mainViewModel: MainViewModel,
) {

    val salesUIState by salesViewModel.salesUIState.collectAsState()


    val listChip = listOf(
        TabItemShared(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.ALL,
            textTab = "Todas",
            iconTab = painterResource(resource = Res.drawable.ic_all),
            onClick = {
                salesViewModel.onValueSaleChanged(
                    field = SaleField.CHIP,
                    value = SelectedChipSales.ALL
                )
            }
        ),
        TabItemShared(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.CASH,
            textTab = "Contado",
            iconTab = painterResource(resource = Res.drawable.ic_contado),
            onClick = {
                salesViewModel.onValueSaleChanged(
                    field = SaleField.CHIP,
                    value = SelectedChipSales.CASH
                )
            }
        ),
        TabItemShared(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.CREDIT,
            textTab = "Crédito",
            iconTab = painterResource(resource = Res.drawable.ic_credit_card),
            onClick = {
                salesViewModel.onValueSaleChanged(
                    field = SaleField.CHIP,
                    value = SelectedChipSales.CREDIT
                )
            }
        ),
    )

    SalesListContent(
        salesViewModel = salesViewModel,
        mainViewModel = mainViewModel,
        designTokens = designTokens,
        headerContent = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = designTokens.spacing.verticalItemSpacing),
                verticalArrangement = Arrangement.spacedBy(designTokens.spacing.verticalItemSpacing)
            ) {
                SharedCardDesign(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let {
                            if (designTokens.isWide) it.widthIn(max = 600.dp)
                                .align(Alignment.CenterHorizontally) else it
                        },
                    designTokens = designTokens
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = designTokens.spacing.cardPadding)
                    ) {
                        SectionDateSales(
                            designTokens = designTokens,
                            salesUIState = salesUIState,
                            salesViewModel = salesViewModel
                        )
                    }
                }
                ItemSalesTab(listChip, designTokens)
            }
        }
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionDateSales(
    designTokens: DesignTokens,
    salesUIState: SalesUIState,
    salesViewModel: SalesViewModel
) {
    var showDatePicker by rememberSaveable { mutableStateOf(value = false) }
    var showError by rememberSaveable { mutableStateOf(value = false) }
    var editingField by rememberSaveable { mutableStateOf<FilterSaleField?>(null) }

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
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            SharedImage(
                background = Color.Transparent,
                painter = painterResource(resource = Res.drawable.ic_calendar),
                tint = loginButtonBackground,
                isOnlyImage = true,
                designTokens = designTokens
            )
            Spacer(modifier = Modifier.width(width = designTokens.spacing.horizontalSpacing))
            Text(
                text = "Filtrar por fecha",
                modifier = Modifier.weight(weight = 1f),
                fontSize = designTokens.typography.bodyFontSize,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium
            )
            TextButton(
                enabled = salesUIState.fromDate.isNotEmpty() && salesUIState.toDate.isNotEmpty(),
                onClick = {
                    salesViewModel.clearDateFilters()
                },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (salesUIState.fromDate.isNotEmpty() && salesUIState.toDate.isNotEmpty())
                        Color(0xFFECFDF5)
                    else
                        Color(0xFFF3F4F6),
                    contentColor = if (salesUIState.fromDate.isNotEmpty() && salesUIState.toDate.isNotEmpty())
                        Color(0xFF047857)
                    else
                        Color(0xFF9CA3AF)
                ),
                modifier = Modifier.padding(all = designTokens.spacing.cardPadding),
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape),
            ) {
                Text(
                    text = "Limpiar filtros",
                    fontSize = designTokens.typography.supportingContentFontSize,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
        if (designTokens.isWide) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
            ) {
                DateFields(
                    salesUIState = salesUIState,
                    designTokens = designTokens
                ) { field ->
                    editingField = field
                    showDatePicker = true
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
            ) {
                DateFields(
                    salesUIState = salesUIState,
                    designTokens = designTokens
                ) { field ->
                    editingField = field
                    showDatePicker = true
                }
            }
        }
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
                            salesViewModel.onFieldValueFilterChange(
                                newValue = formattedDate,
                                fieldSale = editingField!!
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


@Composable
fun ItemSalesTab(listChip: List<TabItemShared>, designTokens: DesignTokens) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = if (designTokens.isWide) Alignment.Center else Alignment.CenterStart
    ) {
        LazyRow(
            modifier = if (designTokens.isWide) Modifier.widthIn(max = 600.dp) else Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalItemSpacing),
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
}

@Composable
private fun RowScope.DateFields(
    salesUIState: SalesUIState,
    designTokens: DesignTokens,
    onDateClick: (FilterSaleField) -> Unit
) {
    DateFieldsContent(
        salesUIState = salesUIState,
        designTokens = designTokens,
        modifier = Modifier.weight(1f),
        onDateClick = onDateClick
    )
}

@Composable
private fun DateFields(
    salesUIState: SalesUIState,
    designTokens: DesignTokens,
    onDateClick: (FilterSaleField) -> Unit
) {
    DateFieldsContent(
        salesUIState = salesUIState,
        designTokens = designTokens,
        modifier = Modifier.fillMaxWidth(),
        onDateClick = onDateClick
    )
}

@Composable
private fun DateFieldsContent(
    salesUIState: SalesUIState,
    designTokens: DesignTokens,
    modifier: Modifier,
    onDateClick: (FilterSaleField) -> Unit
) {
    CustomOutlinedTextField(
        textFieldData = TextFieldData(
            modifier = modifier,
            value = salesUIState.fromDate,
            text = "Desde",
            placeholder = "dd/mm/aaaa",
            isLoading = false,
            isFilterMovement = true,
            warningError = null,
            trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
            designTokens = designTokens,
            onValueChange = {},
            onClick = {
                onDateClick(FilterSaleField.FROM_DATE)
            }
        )
    )
    CustomOutlinedTextField(
        textFieldData = TextFieldData(
            modifier = modifier,
            value = salesUIState.toDate,
            text = "Hasta",
            placeholder = "dd/mm/aaaa",
            isFilterMovement = true,
            warningError = null,
            trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
            designTokens = designTokens,
            onValueChange = {},
            onClick = {
                onDateClick(FilterSaleField.TO_DATE)
            },
        )
    )
}