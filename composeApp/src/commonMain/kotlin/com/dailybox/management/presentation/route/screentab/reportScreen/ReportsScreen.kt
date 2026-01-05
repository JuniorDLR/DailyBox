package com.dailybox.management.presentation.route.screentab.reportScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.dailybox.management.util.DateUtils
import com.dailybox.management.util.capitalizeFirstLetter
import com.dailybox.management.util.NumberFormatter


@Composable
fun ReportsScreen(
    reportViewModel: ReportViewModel,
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

    // Dynamic Data Mapping
    val productHeaders = listOf("PRODUCTO", "CANTIDAD", "VENTAS", "INVERSIÓN", "GANANCIA")
    val productRows = reportUIState.productReports.map { item ->
        listOf(
            TableItem(text = "${item.productName.capitalizeFirstLetter()} ${item.measure}", isBold = true),
            TableItem(text = item.quantitySold.toString(), textAlign = TextAlign.Center),
            TableItem(text = formatCurrency(item.totalSales), isBold = true),
            TableItem(text = formatCurrency(item.totalInvestment)),
            TableItem(text = formatCurrency(item.profit))
        )
    } + if (reportUIState.productReports.isNotEmpty()) {
        listOf(
            listOf(
                TableItem(
                    text = "Total",
                    isBold = true,
                    color = Color(0xFF15803d)
                ),
                TableItem(
                    text = reportUIState.productReports.sumOf { it.quantitySold }.toString(),
                    isBold = true,
                    textAlign = TextAlign.Center,
                    color = Color(0xFF15803d)
                ),
                TableItem(
                    text = formatCurrency(reportUIState.productReports.sumOf { it.totalSales }),
                    isBold = true,
                    color = Color(0xFF15803d)
                ),
                TableItem(
                    text = formatCurrency(reportUIState.productReports.sumOf { it.totalInvestment }),
                    isBold = true,
                    color = Color(0xFF15803d)
                ),
                TableItem(
                    text = formatCurrency(reportUIState.productReports.sumOf { it.profit }),
                    isBold = true,
                    color = Color(0xFF15803d)
                )
            )
        )
    } else emptyList()

    val expenseHeaders = listOf("DESCRIPCIÓN", "CATEGORÍA", "FECHA", "MONTO")
    val expenseRows = reportUIState.expenseReports.map { item ->
        listOf(
            TableItem(text = item.description.capitalizeFirstLetter(), isBold = true),
            TableItem(text = "General"), // Placeholder for Category
            TableItem(
                text = "${DateUtils.formatDateDDMMYYYY(item.movementDate)}\n${DateUtils.formatTime12Hour(item.movementDate.hour, item.movementDate.minute)}",
                textAlign = TextAlign.Center
            ),
            TableItem(text = "-" + formatCurrency(item.expenseAmount), color = Color(0xFFEF4444), isBold = true)
        )
    } + if (reportUIState.expenseReports.isNotEmpty()) {
        listOf(
            listOf(
                TableItem(
                    text = "Total Gastos",
                    isBold = true,
                    color = Color(0xFF7F1D1D)
                ),
                TableItem(text = ""),
                TableItem(text = ""),
                TableItem(text = "-" + formatCurrency(reportUIState.expenseReports.sumOf { it.expenseAmount }), color = Color(0xFF7F1D1D), isBold = true)
            )
        )
    } else emptyList()


    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val maxWidth = maxWidth
        val useSideBySide = maxWidth >= 1000.dp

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
                    }
                }
            }
            item {
                EarningsSummary(
                    designTokens = designTokens,
                    totalSales = reportUIState.totalSales,
                    netProfit = reportUIState.totalProfit
                )
            }

            if (useSideBySide) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        // Reporte por Producto
                        Box(modifier = Modifier.weight(1f)) {
                            SharedTable(
                                title = "Reporte por Producto",
                                headers = productHeaders,
                                rows = productRows.take(5), // Preview first 5
                                designTokens = designTokens,
                                columnWeights = listOf(2f, 1f, 1.5f, 1.5f, 1.5f),
                                headerAlignments = mapOf(1 to TextAlign.Center),
                                onViewAllClick = { reportViewModel.openFullReportUI(ReportType.PRODUCTS) }
                            )
                        }

                        // Reporte de Gastos
                        Box(modifier = Modifier.weight(1f)) {
                            SharedTable(
                                title = "Reporte de Gastos",
                                headers = expenseHeaders,
                                rows = expenseRows.take(5), // Preview first 5
                                designTokens = designTokens,
                                columnWeights = listOf(2.5f, 2f, 2f, 2f),
                                headerAlignments = mapOf(2 to TextAlign.Center),
                                onViewAllClick = { reportViewModel.openFullReportUI(ReportType.EXPENSES) },
                                modifier = Modifier.padding(bottom = designTokens.spacing.screenPadding)
                            )
                        }
                    }
                }
            } else {
                item {
                    // Reporte por Producto
                    SharedTable(
                        title = "Reporte por Producto",
                        headers = productHeaders,
                        rows = productRows.take(5), // Preview first 5
                        designTokens = designTokens,
                        columnWeights = listOf(2f, 1f, 1.5f, 1.5f, 1.5f),
                        headerAlignments = mapOf(1 to TextAlign.Center),
                        onViewAllClick = { reportViewModel.openFullReportUI(ReportType.PRODUCTS) }
                    )
                }

                item {
                    // Reporte de Gastos
                    SharedTable(
                        title = "Reporte de Gastos",
                        headers = expenseHeaders,
                        rows = expenseRows.take(5), // Preview first 5
                        designTokens = designTokens,
                        columnWeights = listOf(2.5f, 2f, 2f, 2f),
                        headerAlignments = mapOf(2 to TextAlign.Center),
                        onViewAllClick = { reportViewModel.openFullReportUI(ReportType.EXPENSES) },
                        modifier = Modifier.padding(bottom = designTokens.spacing.screenPadding)
                    )
                }
            }
        }
    }

    // Full Report Dialog Logic
    if (reportUIState.showFullReport != null) {
        val (headers, _, weights) = when (reportUIState.showFullReport) {
            ReportType.PRODUCTS -> Triple(productHeaders, productRows, listOf(2f, 1f, 1.2f, 1.2f, 1.2f))
            ReportType.EXPENSES -> Triple(expenseHeaders, expenseRows, listOf(2.5f, 2f, 2f, 2f))
            null -> Triple(emptyList(), emptyList(), emptyList()) // Should not happen
        }

        key(reportUIState.showFullReport) {
            FullReportView(
                type = reportUIState.showFullReport!!,
                reportViewModel = reportViewModel,
                onDismiss = { reportViewModel.dismissFullReportUI() },
                designTokens = designTokens,
                headers = headers,
                columnWeights = weights,

                headerAlignments = if (reportUIState.showFullReport == ReportType.EXPENSES) mapOf(2 to TextAlign.Center) else mapOf(1 to TextAlign.Center)
            )
        }
    }
}

@Composable
fun EarningsSummary(
    designTokens: DesignTokens,
    totalSales: Double,
    netProfit: Double
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalItemSpacing)

    ) {
        SharedSummary(
            modifier = Modifier.weight(weight = 1f),
            title = "Ventas totales",
            amount = formatCurrency(totalSales),
            designTokens = designTokens
        )

        SharedSummary(
            modifier = Modifier.weight(weight = 1f),
            title = "Ganancias neto",
            amount = formatCurrency(netProfit),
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

fun formatCurrency(amount: Double): String {
    return NumberFormatter.formatCurrency(amount)
}

