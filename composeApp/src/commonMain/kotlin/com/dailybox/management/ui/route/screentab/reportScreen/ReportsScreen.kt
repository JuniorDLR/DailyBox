package com.dailybox.management.ui.route.screentab.reportScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.screentab.reportScreen.model.SelectedChipReport
import com.dailybox.management.ui.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.ui.route.screentab.salesScreen.FilterDate
import com.dailybox.management.ui.route.screentab.salesScreen.ItemSalesTab
import com.dailybox.management.ui.route.screentab.salesScreen.SalesTabItem
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.getAppDesignTokens
import com.dailybox.management.ui.theme.loginButtonBackground
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun ReportsScreen(
    reportViewModel: ReportViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    widthSizeClass: WindowWidthSizeClass
) {

    Box(modifier = modifier) {
        ReportBody(reportViewModel = reportViewModel,widthSizeClass=widthSizeClass)
    }

}

@Composable
fun ReportBody(reportViewModel: ReportViewModel, widthSizeClass: WindowWidthSizeClass) {
    val designTokens = getAppDesignTokens(widthSizeClass = widthSizeClass)

    val reportUIState by reportViewModel.reportUIState.collectAsState()

    val listChip = listOf(
        SalesTabItem(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.TODAY,
            textTab = "Hoy",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.TODAY) }
        ),
        SalesTabItem(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.THIS_WEEK,
            textTab = "Esta Semana",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.THIS_WEEK) }
        ),
        SalesTabItem(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.THIS_MONTH,
            textTab = "Este Mes",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.THIS_MONTH) }
        ),
        SalesTabItem(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.ALL,
            textTab = "Todo el historial",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.ALL) }
        ),

        )
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SharedCardDesign(
            modifier = Modifier
                .fillMaxWidth(),
            designTokens = designTokens
        ) {
            FilterTab(listChip = listChip,designTokens=designTokens)
            FilterDate(
                designTokens = designTokens
            )
            ButtonSharedLS(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                buttonText = "Aplicar filtros",
                onClicked = {},
                isLoading = false,
                designTokens=designTokens
            )
            Spacer(modifier = Modifier.padding(bottom = 10.dp))
        }
        EarningsSummary()

    }
}

@Composable
fun EarningsSummary() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = 18.dp)

    ) {
        SharedSummary(
            modifier = Modifier.weight(weight = 1f),
            title = "Ventas totales",
            amount = "$1530.00",
        )

        SharedSummary(
            modifier = Modifier.weight(weight = 1f),
            title = "Ganancias neto",
            amount = "$1392.08",
        )
    }

}

@Composable
fun SharedSummary(
    modifier: Modifier = Modifier,
    title: String,
    amount: String
) {
    Box(
        modifier = modifier
            .background(
                color = loginButtonBackground,
                shape = RoundedCornerShape(12.dp)
            )
            .padding(all = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = title,
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 16.sp,
                fontWeight = FontWeight.Normal
            )
            Text(
                text = amount,
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun FilterTab(listChip: List<SalesTabItem>, designTokens: DesignTokens) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Filtros",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp,
            textAlign = TextAlign.Start
        )
        ItemSalesTab(
            listChip = listChip,
            designTokens = designTokens

        )
    }
}

