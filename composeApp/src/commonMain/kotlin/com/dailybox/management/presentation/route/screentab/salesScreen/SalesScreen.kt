package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.util.DateUtils
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.presentation.route.screentab.salesScreen.model.FilterSaleField
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SelectedChipSales
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.InfoCard
import com.dailybox.management.presentation.route.shared.InfoCardData
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.DetailSalesRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.EmptyContent
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.ErrorContent
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.LoadingContent
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SaleField
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.SelectedCard
import com.dailybox.management.presentation.route.shared.TabItemShared
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_all
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_contado
import dailybox.composeapp.generated.resources.ic_credit_card
import dailybox.composeapp.generated.resources.ic_sales
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import org.jetbrains.compose.resources.painterResource


@Composable
fun SalesScreen(
    salesViewModel: SalesViewModel,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    mainViewModel: MainViewModel,
    onEditSale: (Long) -> Unit
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)

    Box(modifier = modifier) {
        SalesBody(
            designTokens = designTokens,
            salesViewModel = salesViewModel,
            mainViewModel = mainViewModel,
            onEditSale = onEditSale
        )
    }
}

@Composable
fun SalesBody(
    designTokens: DesignTokens,
    salesViewModel: SalesViewModel,
    mainViewModel: MainViewModel,
    onEditSale: (Long) -> Unit
) {

    val salesUIState by salesViewModel.salesUIState.collectAsState()
    val lazyListState = rememberLazyListState()

    LaunchedEffect(salesUIState.items.size) {
        snapshotFlow { 
            lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index 
        }
        .distinctUntilChanged()
        .collect { lastVisibleIndex ->
            if (lastVisibleIndex == salesUIState.items.size - 1 && 
                !salesUIState.endReached && 
                !salesUIState.isLoading && 
                salesUIState.items.isNotEmpty()) {
                salesViewModel.loadNextItems()
            }
        }
    }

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

    LazyColumn(
        state = lazyListState,
        modifier = Modifier
            .fillMaxSize()
            .padding(all = designTokens.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        item {
            SharedCardDesign(
                modifier = Modifier.fillMaxWidth(),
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
        }

        item {
            ItemSalesTab(listChip, designTokens)
        }

        if (salesUIState.items.isEmpty() && salesUIState.isLoading) {
            item {
                LoadingContent()
            }
        } else if (salesUIState.error != null) {
            item {
                ErrorContent(
                    title = salesUIState.error ?: "Ocurrió un error al cargar las ventas.",
                    designTokens = designTokens
                )
            }
        } else if (salesUIState.items.isEmpty() && !salesUIState.isLoading) {
            item {
                EmptyContent(
                    designTokens = designTokens,
                    title = if (salesUIState.fromDate.isNotEmpty()) "No hay ventas en el rango de fechas seleccionado." else "No hay ventas registradas aún."
                )
            }
        } else {
            items(
                items = salesUIState.items,
                key = { it.sale.id }
            ) { saleWithClient ->
                val sale = saleWithClient.sale
                val firstName = saleWithClient.clientFirstName ?: ""
                val lastName = saleWithClient.clientLastName ?: ""
                val fullName = if (sale.isCredit) {
                    "$firstName $lastName".trim()
                } else null

                val cardData = InfoCardData(
                    id = sale.id,
                    title = formatCordobas(sale.totalSale),
                    badgeText = if (sale.isCredit) "Crédito" else "Contado",
                    label = "Fecha:",
                    value = DateUtils.formatDateTimeSpanish(sale.saleDate),
                    extraValue = fullName,
                    iconRes = Res.drawable.ic_sales,
                    selectedCard = SelectedCard.SALE,
                    isActiveDebts = false
                )

                InfoCard(
                    data = cardData,
                    onDoubleTap = {
                        cardData.id?.let { id ->
                            mainViewModel.navigateTo(
                                route = DetailSalesRoute(idSale = id)
                            )
                        }
                    },
                    onTap = {
                        cardData.id?.let { id ->
                            onEditSale(id)
                        }
                    },
                    onLongPress = {
                        cardData.id?.let { id ->
                            onEditSale(id)
                        }
                    },
                    designTokens = designTokens
                )
            }

            if (salesUIState.isLoading && salesUIState.items.isNotEmpty()) {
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
    }
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SectionDateSales(
    designTokens: DesignTokens,
    salesUIState: com.dailybox.management.presentation.route.screentab.salesScreen.model.SalesUIState,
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
        ) {
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.weight(weight = 1f),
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
                        editingField = FilterSaleField.FROM_DATE
                        showDatePicker = true
                    }
                )
            )
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.weight(weight = 1f),
                    value = salesUIState.toDate,
                    text = "Hasta",
                    placeholder = "dd/mm/aaaa",
                    isFilterMovement = true,
                    warningError = null,
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
                    designTokens = designTokens,
                    onValueChange = {},
                    onClick = {
                        editingField = FilterSaleField.TO_DATE
                        showDatePicker = true
                    },
                )
            )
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
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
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