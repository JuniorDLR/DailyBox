package com.dailybox.management.presentation.route.screentab.reportScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.tableBorderColor
import com.dailybox.management.presentation.theme.tableRowTextColor
import com.dailybox.management.util.NumberFormatter
import com.dailybox.management.util.DateUtils
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter

@Composable
actual fun FullReportContent(
    type: ReportType,
    reportViewModel: ReportViewModel,
    designTokens: DesignTokens,
    columnWeights: List<Float>,
    modifier: Modifier
) {
    val reportUIState by reportViewModel.reportUIState.collectAsState()
    val listState = rememberLazyListState()

    if (type == ReportType.PRODUCTS) {
        val pagingState = reportUIState.productPagingItems
        
        LaunchedEffect(listState) {
            snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
                .distinctUntilChanged()
                .filter { index ->
                    index != -1 && index >= pagingState.items.size - 5 && !pagingState.endReached && !pagingState.isLoading
                }
                .collect {
                    reportViewModel.loadNextProducts()
                }
        }

        LazyColumn(
            state = listState,
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(items = pagingState.items) { index, item ->
                 Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.productName,
                        color = tableRowTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = designTokens.typography.bodyFontSize,
                        modifier = Modifier.weight(columnWeights.getOrElse(0) { 1f }),
                        textAlign = TextAlign.Start
                    )
                    Text(
                        text = NumberFormatter.formatCurrency(item.totalSales),
                        color = tableRowTextColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = designTokens.typography.bodyFontSize,
                        modifier = Modifier.weight(columnWeights.getOrElse(1) { 1f }),
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = NumberFormatter.formatCurrency(item.totalInvestment),
                        color = tableRowTextColor,
                        fontWeight = FontWeight.Normal,
                        fontSize = designTokens.typography.bodyFontSize,
                        modifier = Modifier.weight(columnWeights.getOrElse(2) { 1f }),
                        textAlign = TextAlign.End
                    )
                    Text(
                        text = NumberFormatter.formatCurrency(item.profit),
                        color = tableRowTextColor,
                        fontWeight = FontWeight.Normal,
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

            // Totals Row for Products
            if (reportUIState.productReports.isNotEmpty() && pagingState.endReached) {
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
                                text = NumberFormatter.formatCurrency(reportUIState.productReports.sumOf { it.totalSales }),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(1) { 1f }),
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = NumberFormatter.formatCurrency(reportUIState.productReports.sumOf { it.totalInvestment }),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(2) { 1f }),
                                textAlign = TextAlign.End
                            )
                            Text(
                                text = NumberFormatter.formatCurrency(reportUIState.productReports.sumOf { it.profit }),
                                color = Color(0xFF15803d),
                                fontWeight = FontWeight.Bold,
                                fontSize = designTokens.typography.bodyFontSize,
                                modifier = Modifier.weight(columnWeights.getOrElse(3) { 1f }),
                                textAlign = TextAlign.End
                            )
                        }
                    }
                }
            }

            if (pagingState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    } else {
        val pagingState = reportUIState.expensePagingItems
        
        LaunchedEffect(listState) {
            snapshotFlow { listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
                .distinctUntilChanged()
                .filter { index ->
                    index != -1 && index >= pagingState.items.size - 5 && !pagingState.endReached && !pagingState.isLoading
                }
                .collect {
                    reportViewModel.loadNextExpenses()
                }
        }

        LazyColumn(
            state = listState,
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(items = pagingState.items) { index, item ->
                 Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.description,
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

            // Totals Row for Expenses
            if (reportUIState.expenseReports.isNotEmpty() && pagingState.endReached) {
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
                                text = "-" + NumberFormatter.formatCurrency(reportUIState.expenseReports.sumOf { it.expenseAmount }),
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

            if (pagingState.isLoading) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
        }
    }
}
