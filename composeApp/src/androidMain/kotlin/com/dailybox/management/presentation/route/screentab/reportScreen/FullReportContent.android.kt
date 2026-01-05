package com.dailybox.management.presentation.route.screentab.reportScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.tableBorderColor
import com.dailybox.management.presentation.theme.tableRowTextColor
import com.dailybox.management.util.NumberFormatter
import com.dailybox.management.util.DateUtils
import com.dailybox.management.util.capitalizeFirstLetter

@Composable
actual fun FullReportContent(
    type: ReportType,
    reportViewModel: ReportViewModel,
    designTokens: DesignTokens,
    columnWeights: List<Float>,
    modifier: Modifier
) {
    if (type == ReportType.PRODUCTS) {
        val productPagingItems = reportViewModel.productPagingFlow.collectAsLazyPagingItems()
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(productPagingItems.itemCount) { index ->
                val item = productPagingItems[index]
                if (item != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${item.productName.capitalizeFirstLetter()} ${item.measure}",
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(0) { 1f }),
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = item.quantitySold.toString(),
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Normal,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(1) { 1f }),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = NumberFormatter.formatCurrency(item.totalSales),
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(2) { 1f }),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = NumberFormatter.formatCurrency(item.totalInvestment),
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Normal,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(3) { 1f }),
                            textAlign = TextAlign.End
                        )
                        Text(
                            text = NumberFormatter.formatCurrency(item.profit),
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Normal,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(4) { 1f }),
                            textAlign = TextAlign.End
                        )
                    }
                    HorizontalDivider(
                        color = tableBorderColor.copy(alpha = 0.5f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            // Handle Loading and Error
            when (val state = productPagingItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is LoadState.Error -> {
                    item {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Error: ${state.error.message}")
                            TextButton(onClick = { productPagingItems.retry() }) { Text("Reintentar") }
                        }
                    }
                }
                else -> {}
            }

            // Totals Row for Products
            val productReports = reportViewModel.reportUIState.value.productReports
            if (productReports.isNotEmpty() && productPagingItems.loadState.append.endOfPaginationReached) {
                item {
                    Column {
                        HorizontalDivider(
                            color = tableBorderColor,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total",
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(0) { 1f }),
                                textAlign = TextAlign.Start
                            )
                            Text(
                                text = productReports.sumOf { it.quantitySold }.toString(),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(1) { 1f }),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = NumberFormatter.formatCurrency(productReports.sumOf { it.totalSales }),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(2) { 1f }),
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = NumberFormatter.formatCurrency(productReports.sumOf { it.totalInvestment }),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(3) { 1f }),
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = NumberFormatter.formatCurrency(productReports.sumOf { it.profit }),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(4) { 1f }),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    } else {
        val expensePagingItems = reportViewModel.expensePagingFlow.collectAsLazyPagingItems()
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(expensePagingItems.itemCount) { index ->
                val item = expensePagingItems[index]
                if (item != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = item.description.capitalizeFirstLetter(),
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(0) { 1f }),
                            textAlign = TextAlign.Start
                        )
                        Text(
                            text = "General",
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Normal,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(1) { 1f }),
                            textAlign = TextAlign.End
                        )
                        val dateStr = "${DateUtils.formatDateDDMMYYYY(item.movementDate)}\n${DateUtils.formatTime12Hour(item.movementDate.hour, item.movementDate.minute)}"
                        Text(
                            text = dateStr,
                            color = tableRowTextColor,
                            fontWeight = FontWeight.Normal,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(2) { 1f }),
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "-" + NumberFormatter.formatCurrency(item.expenseAmount),
                            color = Color(0xFFEF4444),
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.bodyFontSize,
                            modifier = Modifier.weight(columnWeights.getOrElse(3) { 1f }),
                            textAlign = TextAlign.End
                        )
                    }
                    HorizontalDivider(
                        color = tableBorderColor.copy(alpha = 0.5f),
                        thickness = 0.5.dp,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            // Handle Loading and Error
            when (val state = expensePagingItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item {
                        Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }
                }
                is LoadState.Error -> {
                    item {
                        Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "Error: ${state.error.message}")
                            TextButton(onClick = { expensePagingItems.retry() }) { Text("Reintentar") }
                        }
                    }
                }
                else -> {}
            }

            // Totals Row for Expenses
            val expenseReports = reportViewModel.reportUIState.value.expenseReports
            if (expenseReports.isNotEmpty() && expensePagingItems.loadState.append.endOfPaginationReached) {
                item {
                    Column {
                        HorizontalDivider(
                            color = tableBorderColor,
                            thickness = 1.dp,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Total Gastos",
                                color = Color(0xFF7F1D1D),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(0) { 1f }),
                                textAlign = TextAlign.Start
                            )
                            Text(text = "", modifier = Modifier.weight(columnWeights.getOrElse(1) { 1f }))
                            Text(text = "", modifier = Modifier.weight(columnWeights.getOrElse(2) { 1f }))
                            Text(
                                text = "-" + NumberFormatter.formatCurrency(expenseReports.sumOf { it.expenseAmount }),
                                color = Color(0xFF7F1D1D),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(3) { 1f }),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }
        }
    }
}
