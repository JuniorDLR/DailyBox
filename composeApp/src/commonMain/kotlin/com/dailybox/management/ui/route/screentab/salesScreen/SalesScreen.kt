package com.dailybox.management.ui.route.screentab.salesScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.ChipDesign
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.ui.route.screentab.salesScreen.model.SelectedChipSales
import com.dailybox.management.ui.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.route.shared.TextFieldData
import com.dailybox.management.ui.theme.loginButtonBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_all
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_circle_check
import dailybox.composeapp.generated.resources.ic_contado
import dailybox.composeapp.generated.resources.ic_credit_card
import dailybox.composeapp.generated.resources.ic_pendiente
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun SalesScreen(
    salesViewModel: SalesViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    widthSizeClass: WindowWidthSizeClass
) {

    Box(modifier = modifier) {
        SalesBody(
            widthSizeClass = widthSizeClass,
            salesViewModel = salesViewModel
        )
    }
}

@Composable
fun SalesBody(widthSizeClass: WindowWidthSizeClass, salesViewModel: SalesViewModel) {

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
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth()
            .padding(all = 16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            ItemSalesTab(listChip)
            FilterDate()

        }
    }


}

@Composable
fun FilterDate() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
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
            Text(text = "Filtrar por fecha")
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
        horizontalArrangement = Arrangement.spacedBy(space = 10.dp),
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