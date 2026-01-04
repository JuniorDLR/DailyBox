package com.dailybox.management.presentation.route.screentab.reportScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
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
import com.dailybox.management.presentation.route.screentab.reportScreen.viewmodel.ReportViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.containerColorCard
import com.dailybox.management.presentation.theme.modalTitleColor
import com.dailybox.management.presentation.theme.tableBorderColor
import com.dailybox.management.presentation.theme.tableHeaderTextColor

@Composable
fun FullReportView(
    type: ReportType,
    reportViewModel: ReportViewModel,
    onDismiss: () -> Unit,
    designTokens: DesignTokens,
    headers: List<String>,
    columnWeights: List<Float>,
    headerAlignments: Map<Int, TextAlign> = emptyMap()
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .heightIn(min = 400.dp, max = 600.dp),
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
                        // Determine alignment
                        val defaultAlign = if (index == 0) TextAlign.Start else TextAlign.End
                        val finalAlign = headerAlignments[index] ?: defaultAlign

                        Text(
                            text = header.uppercase(),
                            color = tableHeaderTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.textSmall,
                            modifier = Modifier.weight(columnWeights.getOrElse(index) { 1f }),
                            textAlign = finalAlign
                        )
                    }
                }

                HorizontalDivider(
                    color = tableBorderColor,
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                FullReportContent(
                    type = type,
                    reportViewModel = reportViewModel,
                    designTokens = designTokens,
                    modifier = Modifier.weight(1f, fill = false),
                    columnWeights = columnWeights
                )
            }
        }
    }
}

@Composable
expect fun FullReportContent(
    type: ReportType,
    reportViewModel: ReportViewModel,
    designTokens: DesignTokens,
    columnWeights: List<Float>,
    modifier: Modifier = Modifier
)
