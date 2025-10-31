package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.dailybox.management.presentation.route.model.AppScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SelectedChipSales
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.InfoCard
import com.dailybox.management.presentation.route.shared.InfoCardData
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.model.SaleField
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.SelectedCard
import com.dailybox.management.presentation.route.shared.TabItemShared
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_all
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_circle_check
import dailybox.composeapp.generated.resources.ic_contado
import dailybox.composeapp.generated.resources.ic_credit_card
import dailybox.composeapp.generated.resources.ic_sales
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun SalesScreen(
    salesViewModel: SalesViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    mainViewModel: MainViewModel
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
    mainViewModel: MainViewModel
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
        TabItemShared(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.PAID,
            textTab = "Pagado",
            iconTab = painterResource(resource = Res.drawable.ic_circle_check),
            onClick = {
                salesViewModel.onValueSaleChanged(
                    field = SaleField.CHIP,
                    value = SelectedChipSales.PAID
                )
            }
        ),
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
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
                    FilterDate(designTokens = designTokens)
                }
            }
        }
        item {
            ItemSalesTab(listChip, designTokens)
        }
        items(count = 100) {
            InfoCard(
                data = InfoCardData(
                    title = "$15.80",
                    badgeText = "Contado",
                    label = "Fecha:",
                    value = "2023-10-25",
                    extraValue = "Juan Pérez",
                    iconRes = Res.drawable.ic_sales,
                    selectedCard = SelectedCard.SALE,
                    isActiveDebts = false
                ),
                onDoubleTap = {
                    mainViewModel.navigateTo(route = AppScreen.DetailSalesScreen.route)
                },
                designTokens = designTokens
            )
        }
    }
}


@Composable
fun FilterDate(designTokens: DesignTokens) {
    var fechaDesde by remember { mutableStateOf(value = "123") }
    var fechaHasta by remember { mutableStateOf(value = "123") }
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
                enabled = fechaDesde.isNotEmpty() || fechaHasta.isNotEmpty(),
                onClick = {
                    fechaDesde = ""
                    fechaHasta = ""
                },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (fechaDesde.isNotEmpty() || fechaHasta.isNotEmpty())
                        Color(0xFFECFDF5)
                    else
                        Color(0xFFF3F4F6),
                    contentColor = if (fechaDesde.isNotEmpty() || fechaHasta.isNotEmpty())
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
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
        ) {
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.weight(weight = 1f),
                    value = "",
                    text = "Desde",
                    placeholder = "dd/mm/aaaa",
                    onValueChange = {},
                    isLoading = false,
                    warningError = null,
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
                    designTokens = designTokens
                )
            )
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.weight(weight = 1f),
                    value = "",
                    text = "Hasta",
                    placeholder = "dd/mm/aaaa",
                    onValueChange = {},
                    isLoading = false,
                    warningError = null,
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar),
                    designTokens = designTokens
                )
            )
        }
    }
}

@Composable
fun ItemSalesTab(listChip: List<TabItemShared>, designTokens: DesignTokens) {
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