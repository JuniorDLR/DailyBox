package com.dailybox.management.ui.route.screentab.salesScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.ChipDesign
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.ui.route.screentab.salesScreen.model.SelectedChipSales
import com.dailybox.management.ui.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.InfoCard
import com.dailybox.management.ui.route.shared.InfoCardData
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.route.shared.TextFieldData
import com.dailybox.management.ui.route.viewmodel.MainViewModel
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.navItemInactiveColor
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_all
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_circle_check
import dailybox.composeapp.generated.resources.ic_contado
import dailybox.composeapp.generated.resources.ic_credit_card
import dailybox.composeapp.generated.resources.ic_pendiente
import dailybox.composeapp.generated.resources.ic_sales
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun SalesScreen(
    salesViewModel: SalesViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    widthSizeClass: WindowWidthSizeClass,
    mainViewModel: MainViewModel
) {

    Box(modifier = modifier) {
        SalesBody(
            widthSizeClass = widthSizeClass,
            salesViewModel = salesViewModel,
            mainViewModel = mainViewModel
        )
    }
}

@Composable
fun SalesBody(
    widthSizeClass: WindowWidthSizeClass,
    salesViewModel: SalesViewModel,
    mainViewModel: MainViewModel
) {

    val salesUIState by salesViewModel.salesUIState.collectAsState()


    val listChip = listOf(
        SalesTabItem(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.ALL,
            textTab = "Todas",
            iconTab = painterResource(resource = Res.drawable.ic_all),
            onClick = { salesViewModel.selectChipDebt(chip = SelectedChipSales.ALL) }
        ),
        SalesTabItem(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.CASH,
            textTab = "Contado",
            iconTab = painterResource(resource = Res.drawable.ic_contado),
            onClick = { salesViewModel.selectChipDebt(chip = SelectedChipSales.CASH) }
        ),
        SalesTabItem(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.CREDIT,
            textTab = "Crédito",
            iconTab = painterResource(resource = Res.drawable.ic_credit_card),
            onClick = { salesViewModel.selectChipDebt(chip = SelectedChipSales.CREDIT) }
        ),
        SalesTabItem(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.PENDING,
            textTab = "Pendiente",
            iconTab = painterResource(resource = Res.drawable.ic_pendiente),
            onClick = { salesViewModel.selectChipDebt(chip = SelectedChipSales.PENDING) }
        ),
        SalesTabItem(
            isSelected = salesUIState.selectedChipSales == SelectedChipSales.PAID,
            textTab = "Pagado",
            iconTab = painterResource(resource = Res.drawable.ic_circle_check),
            onClick = { salesViewModel.selectChipDebt(chip = SelectedChipSales.PAID) }
        ),
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SharedCardDesign(
            modifier = Modifier.fillMaxWidth()
        ) {
            FilterDate()
        }
        ItemSalesTab(listChip)
        Spacer(modifier = Modifier.height(height = 20.dp))
        ItemSales(mainViewModel)
    }


}

@Composable
fun ItemSales(mainViewModel: MainViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(100) {
            InfoCard(
                data = InfoCardData(
                    title = "$15.80",
                    badgeText = "Contado",
                    label = "Fecha:",
                    value = "2023-10-25",
                    extraValue = "Juan Pérez",
                    iconRes = Res.drawable.ic_sales,
                    iconTint = navItemInactiveColor,
                    backgroundBox = loginButtonBackground
                ),
                onDoubleTap = {
                    mainViewModel.navigateTo(AppScreen.DetailSalesScreen.route)
                },
                size = 35.dp
            )
        }

    }

}

@Composable
fun FilterDate() {
    var fechaDesde by remember { mutableStateOf(value = "123") }
    var fechaHasta by remember { mutableStateOf(value = "123") }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            SharedImage(
                isOnlyImage = true,
                imageSize = 20.dp,
                background = Color.Transparent,
                painter = painterResource(resource = Res.drawable.ic_calendar),
                tint = loginButtonBackground
            )
            Spacer(modifier = Modifier.width(width = 5.dp))
            Text(text = "Filtrar por fecha", modifier = Modifier.weight(weight = 1f))
            TextButton(
                enabled = fechaDesde.isNotEmpty() || fechaHasta.isNotEmpty(),
                onClick = {
                    fechaDesde = ""
                    fechaHasta = ""
                },
                colors = ButtonDefaults.textButtonColors(
                    containerColor = if (fechaDesde.isNotEmpty() || fechaHasta.isNotEmpty())
                        Color(0xFFECFDF5) // emerald-50
                    else
                        Color(0xFFF3F4F6), // gray-100
                    contentColor = if (fechaDesde.isNotEmpty() || fechaHasta.isNotEmpty())
                        Color(0xFF047857) // emerald-700
                    else
                        Color(0xFF9CA3AF) // gray-400
                ),
                modifier = Modifier
                    .padding(all = 12.dp)
            ) {
                Text(
                    text = "Limpiar filtros",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }


        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 12.dp)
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
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar)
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
                    trailingIcon = painterResource(resource = Res.drawable.ic_calendar)
                )
            )
        }
    }

}

@Composable
fun ItemSalesTab(listChip: List<SalesTabItem>) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items(items = listChip, key = { it.textTab }) {
            ChipDesign(
                selected = it.isSelected,
                label = it.textTab,
                onClick = it.onClick,
                leadingIcon = it.iconTab
            )
        }
    }
}