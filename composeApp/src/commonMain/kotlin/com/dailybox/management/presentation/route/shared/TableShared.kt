package com.dailybox.management.presentation.route.shared


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.containerColorCard
import com.dailybox.management.presentation.theme.modalTitleColor
import com.dailybox.management.presentation.theme.tableBorderColor
import com.dailybox.management.presentation.theme.tableHeaderTextColor
import com.dailybox.management.presentation.theme.tableRowTextColor

data class TableItem(
    val text: String,
    val color: Color? = null,
    val isBold: Boolean = false,
    val textAlign: TextAlign? = null
)

@Composable
fun SharedTable(
    title: String,
    headers: List<String>,
    rows: List<List<TableItem>>,
    designTokens: DesignTokens,
    columnWeights: List<Float> = listOf(2f, 1f, 1f, 1f),
    headerAlignments: Map<Int, TextAlign> = emptyMap(), // New parameter
    onViewAllClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape),
        colors = CardDefaults.cardColors(
            containerColor = containerColorCard
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(designTokens.spacing.cardPadding)
        ) {
            // Title
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = modalTitleColor,
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.headerTitleFontSize,
                modifier = Modifier.padding(bottom = designTokens.spacing.verticalCardContentSpacing)
            )


            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                headers.forEachIndexed { index, header ->
                    // Determine alignment: Default logic overridden by headerAlignments[index]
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

           Column(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rows.forEach { rowItems ->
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

            if (onViewAllClick != null) {
                HorizontalDivider(
                    color = tableBorderColor,
                    thickness = 1.dp,
                    modifier = Modifier.padding(top = 12.dp)
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    TextButton(onClick = onViewAllClick) {
                        Text(
                            text = "Ver todos",
                            color = com.dailybox.management.presentation.theme.linkTextColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = designTokens.typography.bodyFontSize
                        )
                    }
                }
            }
        }
    }
}
