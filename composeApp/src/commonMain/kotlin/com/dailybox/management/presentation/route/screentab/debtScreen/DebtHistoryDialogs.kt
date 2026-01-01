package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.presentation.route.screentab.debtScreen.model.ContainerDebtUI
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtItem
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.containerColorCard
import com.dailybox.management.presentation.theme.modalTitleColor
import com.dailybox.management.presentation.theme.tableBorderColor

@Composable
fun FullDebtHistoryDialog(
    debtDetails: List<DebtItem>,
    onDismiss: () -> Unit,
    onPayClicked: (DebtItem) -> Unit,
    designTokens: DesignTokens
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historial Completo: Deudas",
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

                TableHeader()

                HorizontalDivider(
                    color = tableBorderColor,
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(0.dp) // TableRow has padding
                ) {
                    items(debtDetails) { item ->
                        TableRow(
                            item = item,
                            onPayClicked = onPayClicked
                        )
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth().height(1.dp),
                            thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FullContainerHistoryDialog(
    containerDebts: List<ContainerDebtUI>,
    onDismiss: () -> Unit,
    onReturnClicked: (ContainerDebtUI) -> Unit,
    designTokens: DesignTokens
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
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Historial Completo: Envases",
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

                ContainerTableHeader()

                HorizontalDivider(
                    color = tableBorderColor,
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.weight(1f, fill = false),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    items(containerDebts) { item ->
                        ContainerTableRow(
                            item = item,
                            onReturnClicked = onReturnClicked
                        )
                        HorizontalDivider(
                            modifier = Modifier.fillMaxWidth().height(1.dp),
                            thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                        )
                    }
                }
            }
        }
    }
}
