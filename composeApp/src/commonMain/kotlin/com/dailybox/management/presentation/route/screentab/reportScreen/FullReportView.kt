package com.dailybox.management.presentation.route.screentab.reportScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.presentation.route.screentab.reportScreen.model.ReportType
import com.dailybox.management.presentation.route.shared.TableItem
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.containerColorCard
import com.dailybox.management.presentation.theme.modalTitleColor
import com.dailybox.management.presentation.theme.tableBorderColor
import com.dailybox.management.presentation.theme.tableHeaderTextColor
import com.dailybox.management.presentation.theme.tableRowTextColor

@Composable
fun FullReportView(
    type: ReportType,
    onDismiss: () -> Unit,
    designTokens: DesignTokens,
    // In a real app, you might pass the list data directly here
    // For this demo, we'll reuse the static lists from ReportsScreen based on type or just accept them as params
    headers: List<String>,
    rows: List<List<TableItem>>,
    columnWeights: List<Float>
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(max = 600.dp),
            shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape),
            colors = CardDefaults.cardColors(
                containerColor = containerColorCard
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(designTokens.spacing.cardPadding)
            ) {
                // Header with Title and Close Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = when(type) {
                            ReportType.PRODUCTS -> "Reporte Completo: Productos"
                            ReportType.EXPENSES -> "Reporte Completo: Gastos"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        color = modalTitleColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = designTokens.typography.headerTitleFontSize
                    )
                    
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Cerrar",
                            tint = modalTitleColor
                        )
                    }
                }
                
                Spacer(modifier = Modifier.height(16.dp))

                // Table Headers
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    headers.forEachIndexed { index, header ->
                        Text(
                            text = header.uppercase(),
                            color = tableHeaderTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.textSmall,
                            modifier = Modifier.weight(columnWeights.getOrElse(index) { 1f }),
                            textAlign = if (index == 0) TextAlign.Start else TextAlign.End
                        )
                    }
                }

                HorizontalDivider(
                    color = tableBorderColor,
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                // Scrollable List
                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false), // Take remaining space but strictly wrap content if less
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(rows.size) { rowIndex ->
                        val rowItems = rows[rowIndex]
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            rowItems.forEachIndexed { index, item ->
                                Text(
                                    text = item.text,
                                    color = item.color ?: tableRowTextColor,
                                    fontWeight = if (item.isBold) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = designTokens.typography.bodyFontSize,
                                    modifier = Modifier.weight(columnWeights.getOrElse(index) { 1f }),
                                    textAlign = item.textAlign ?: if (index == 0) TextAlign.Start else TextAlign.End
                                )
                            }
                        }
                        HorizontalDivider(
                            color = tableBorderColor.copy(alpha = 0.5f),
                            thickness = 0.5.dp,
                            modifier = Modifier.padding(top = 12.dp)
                        )
                    }
                }
            }
        }
    }
}
