package com.dailybox.management.presentation.route.screentab.reportScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.screentab.reportScreen.model.SelectedChipReport
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.FilterDate
import com.dailybox.management.presentation.route.screentab.salesScreen.ItemSalesTab
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TabItemShared
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun ReportsScreen(
    reportViewModel: ReportViewModel = koinViewModel(),
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass
) {

    Box(modifier = modifier) {
        ReportBody(reportViewModel = reportViewModel, windowSizeClass = windowSizeClass)
    }

}

@Composable
fun ReportBody(reportViewModel: ReportViewModel, windowSizeClass: WindowSizeClass) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)

    val reportUIState by reportViewModel.reportUIState.collectAsState()

    val listChip = listOf(
        TabItemShared(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.TODAY,
            textTab = "Hoy",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.TODAY) }
        ),
        TabItemShared(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.THIS_WEEK,
            textTab = "Esta Semana",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.THIS_WEEK) }
        ),
        TabItemShared(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.THIS_MONTH,
            textTab = "Este Mes",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.THIS_MONTH) }
        ),
        TabItemShared(
            isSelected = reportUIState.selectedChipReport == SelectedChipReport.ALL,
            textTab = "Todo el historial",
            onClick = { reportViewModel.selectChipReport(chip = SelectedChipReport.ALL) }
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
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(all = designTokens.spacing.cardPadding),
                    verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    FilterTab(listChip = listChip, designTokens = designTokens)
                    FilterDate(designTokens = designTokens)
                    ButtonSharedLS(
                        modifier = Modifier
                            .fillMaxWidth(),
                        buttonText = "Aplicar filtros",
                        onClicked = {},
                        isLoading = false,
                        designTokens = designTokens
                    )
                }
            }
        }
        item {
            EarningsSummary(designTokens = designTokens)
        }

    }
}

@Composable
fun EarningsSummary(designTokens: DesignTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalItemSpacing)

    ) {
        SharedSummary(
            modifier = Modifier.weight(weight = 1f),
            title = "Ventas totales",
            amount = "$1530.00",
            designTokens = designTokens
        )

        SharedSummary(
            modifier = Modifier.weight(weight = 1f),
            title = "Ganancias neto",
            amount = "$1392.08",
            designTokens = designTokens
        )
    }

}

@Composable
fun SharedSummary(
    modifier: Modifier = Modifier,
    title: String,
    amount: String,
    designTokens: DesignTokens
) {
    Box(
        modifier = modifier
            .background(
                color = loginButtonBackground,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
            )
            .padding(all = designTokens.spacing.cardPadding)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(space = 4.dp)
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
fun FilterTab(listChip: List<TabItemShared>, designTokens: DesignTokens) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Filtros",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = designTokens.typography.headerTitleFontSize,
            textAlign = TextAlign.Start,
            fontFamily = FontFamily.SansSerif,
        )
        ItemSalesTab(
            listChip = listChip,
            designTokens = designTokens
        )
    }
}

