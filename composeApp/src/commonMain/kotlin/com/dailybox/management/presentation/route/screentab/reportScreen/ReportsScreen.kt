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
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.screentab.reportScreen.model.SelectedChipReport
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.route.screentab.salesScreen.ItemSalesTab
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.SharedTable
import com.dailybox.management.presentation.route.shared.TableItem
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
    val state by reportViewModel.reportUIState.collectAsState() // Assuming reportUIState contains showFullReport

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
    // Move static data here to be accessible for both tables and full view
    // Reporte por Producto
    val productHeaders = listOf("PRODUCTO", "VENTAS", "INVERSIÓN", "GANANCIA")
    val productRows = listOf(
        listOf(
            TableItem(text = "Batido de Fresa", isBold = true),
            TableItem(text = "$117.00", isBold = true),
            TableItem(text = "$35.10"),
            TableItem(text = "$81.90", color = Color(0xFF10B981), isBold = true)
        ),
         listOf(
            TableItem(text = "Protein Bar", isBold = true),
            TableItem(text = "$50.00", isBold = true),
            TableItem(text = "$15.00"),
            TableItem(text = "$35.00", color = Color(0xFF10B981), isBold = true)
        ),
         listOf(
            TableItem(text = "Agua Mineral", isBold = true),
            TableItem(text = "$20.00", isBold = true),
            TableItem(text = "$8.00"),
            TableItem(text = "$12.00", color = Color(0xFF10B981), isBold = true)
        ),
         listOf(
            TableItem(text = "Avena", isBold = true),
            TableItem(text = "$15.00", isBold = true),
            TableItem(text = "$5.00"),
            TableItem(text = "$10.00", color = Color(0xFF10B981), isBold = true)
        ),
         listOf(
            TableItem(text = "Yogurt", isBold = true),
            TableItem(text = "$25.00", isBold = true),
            TableItem(text = "$10.00"),
            TableItem(text = "$15.00", color = Color(0xFF10B981), isBold = true)
        ),
         listOf(
            TableItem(text = "Granola", isBold = true),
            TableItem(text = "$18.00", isBold = true),
            TableItem(text = "$7.00"),
            TableItem(text = "$11.00", color = Color(0xFF10B981), isBold = true)
        )
    )

    // Reporte de Gastos
    val expenseHeaders = listOf("DESCRIPCIÓN", "CATEGORÍA", "FECHA", "MONTO")
    val expenseRows = listOf(
        listOf(
            TableItem(text = "Pago de Luz", isBold = true),
            TableItem(text = "Servicios"),
            TableItem(text = "2025-12-28", textAlign = TextAlign.End),
            TableItem(text = "-$150.00", color = Color(0xFFEF4444), isBold = true)
        ),
        listOf(
            TableItem(text = "Agua Potable", isBold = true),
            TableItem(text = "Servicios"),
            TableItem(text = "2025-12-27", textAlign = TextAlign.End),
            TableItem(text = "-$45.50", color = Color(0xFFEF4444), isBold = true)
        ),
        listOf(
            TableItem(text = "Internet", isBold = true),
            TableItem(text = "Servicios"),
            TableItem(text = "2025-12-23", textAlign = TextAlign.End),
            TableItem(text = "-$30.00", color = Color(0xFFEF4444), isBold = true)
        ),
        listOf(
            TableItem(text = "Gas", isBold = true),
            TableItem(text = "Servicios"),
            TableItem(text = "2025-12-26", textAlign = TextAlign.End),
            TableItem(text = "-$20.00", color = Color(0xFFEF4444), isBold = true)
        ),
        listOf(
            TableItem(
                text = "Total Gastos",
                isBold = true,
                color = Color(0xFF7F1D1D)
            ),
            TableItem(text = ""),
            TableItem(text = ""),
            TableItem(text = "-$245.50", color = Color(0xFF7F1D1D), isBold = true)
        )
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
                    //FilterDate(designTokens = designTokens)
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

        item {
            // Reporte por Producto
            SharedTable(
                title = "Reporte por Producto",
                headers = productHeaders,
                rows = productRows.take(5),
                designTokens = designTokens,
                onViewAllClick = { reportViewModel.openFullReportUI(ReportType.PRODUCTS) }
            )
        }

        item {
            // Reporte de Gastos
            SharedTable(
                title = "Reporte de Gastos",
                headers = expenseHeaders,
                rows = expenseRows.take(5),
                designTokens = designTokens,
                columnWeights = listOf(2.5f, 2f, 2f, 2f),
                onViewAllClick = { reportViewModel.openFullReportUI(ReportType.EXPENSES) },
                modifier = Modifier.padding(bottom = designTokens.spacing.screenPadding)
            )
        }
    }

    // Full Report Dialog Logic
    if (state.showFullReport != null) {
        val (headers, rows, weights) = when (state.showFullReport) {
            ReportType.PRODUCTS -> Triple(productHeaders, productRows, listOf(2f, 1f, 1f, 1f))
            ReportType.EXPENSES -> Triple(expenseHeaders, expenseRows, listOf(2.5f, 2f, 2f, 2f))
            null -> Triple(emptyList(), emptyList(), emptyList()) // Should not happen
        }

        FullReportView(
            type = state.showFullReport!!,
            onDismiss = { reportViewModel.dismissFullReportUI() },
            designTokens = designTokens,
            headers = headers,
            rows = rows,
            columnWeights = weights
        )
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


