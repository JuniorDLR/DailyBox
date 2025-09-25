package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.borderCard
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.modalDangerButtonBackground
import com.dailybox.management.util.NumberFormatter
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun DetailDebtScreen(
    debtViewModel: DebtViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    Box(modifier = Modifier.fillMaxSize()) {
        DetailDebtBody(
            onBackClick = onBackClick,
            debtViewModel = debtViewModel,
            designTokens = designTokens
        )
    }
}

@Composable
fun DetailDebtBody(
    debtViewModel: DebtViewModel,
    onBackClick: () -> Unit,
    designTokens: DesignTokens
) {

    val sampleDebtItems = listOf(
        DebtItem("Pepsi 600ml", 3, "19/10/2023", 66.00, "Pagar"),
        DebtItem("Jugo Del Valle Naranja", 2, "17/10/2023", 56.00, "Pagar"),
        DebtItem("Agua Purificada", 5, "20/10/2023", 40.00, "Pagar")
    )

    HandledCustomScreen(
        title = "Detalles del Moroso",
        content = {
            item {
                SharedCardDesign(
                    modifier = Modifier
                        .fillMaxWidth(),
                    designTokens = designTokens,
                ) {
                    TableHeader()
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height = 1.dp),
                        thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                    )
                    sampleDebtItems.forEachIndexed { index, item ->
                        TableRow(item = item, onPayClicked = { })
                        if (index < sampleDebtItems.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().height(1.dp),
                                thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                            )
                        }
                    }
                }
            }
        },
        onBackClick = onBackClick,
        contentHeader = {
            DetailDebtHeader(designTokens)
            DebtHistorySection()
        },
        designTokens = designTokens,
    )
}


@Composable
fun DetailDebtHeader(designTokens: DesignTokens) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderCardDetail(designTokens)
        MarkAllAsPaidButton()
    }
}

@Composable
fun MarkAllAsPaidButton() {
    Button(
        onClick = { },
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF07966a)),
        shape = RoundedCornerShape(size = 8.dp),
        contentPadding = PaddingValues(vertical = 12.dp)
    ) {
        Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Marcar todas como pagadas",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Text(
            text = "Marcar todas como pagadas",
            color = Color.White,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun DebtHistorySection() {
    Text(
        text = "Historial de Deudas",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    )
}

@Composable
fun TableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Producto",
            modifier = Modifier.weight(1.5f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp
        )
        Text(
            text = "Cant.",
            modifier = Modifier.weight(0.7f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Fecha",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Total",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Estado",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun TableRow(
    item: DebtItem,
    onPayClicked: (DebtItem) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.product,
            modifier = Modifier.weight(1.5f),
            color = Color(0xFF374151),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .weight(0.7f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size = 24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3F4F6))
                    .border(width = 1.dp, color = Color.Gray, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${item.quantity}",
                    color = Color(0xFF4B5563),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = item.date,
            modifier = Modifier.weight(1f),
            color = Color(0xFF4B5563),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Text(
            text = "$${NumberFormatter.formatCurrency(amount = item.total)}",
            modifier = Modifier.weight(1f),
            color = Color(0xFFDC2626),
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            textAlign = TextAlign.Center
        )

        Box(
            modifier = Modifier
                .padding(all = 5.dp)
                .weight(weight = 1f),
            contentAlignment = Alignment.Center
        ) {
            PayButton(onClick = { onPayClicked(item) })
        }
    }
}

@Composable
fun PayButton(
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(size = 12.dp),
        border = BorderStroke(width = 1.dp, color = loginButtonBackground)
    ) {
        Text(
            text = "Pagar",
            color = loginButtonBackground,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun HeaderCardDetail(designTokens: DesignTokens) {
    val debtorName = "María López"
    val isClient = true
    val activeDebtCount = 1
    val totalDebtAmount = 80.50

    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = debtorName,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.Black
                    )
                    if (isClient) {
                        Text(
                            text = "Cliente",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }

                TextButton(
                    onClick = { },
                    contentPadding = PaddingValues(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    ),
                    border = BorderStroke(width = 1.dp, color = borderCard),
                    modifier = Modifier.width(width = 100.dp),
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = Color.Gray,
                        containerColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Editar",
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(Modifier.width(width = 10.dp))
                    Text(
                        text = "Editar",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }


            if (activeDebtCount > 0) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier
                            .background(
                                color = modalDangerButtonBackground,
                                shape = RoundedCornerShape(size = 10.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = "Deuda activa",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "$activeDebtCount deuda activa",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = Color.White,
                            fontSize = 14.sp
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(space = 5.dp)) {
                        Text(
                            text = "$${NumberFormatter.formatCurrency(amount = totalDebtAmount)}",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = modalDangerButtonBackground
                        )
                        Text(
                            text = "Deuda total",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                    }
                }
            }
        }
    }
}
