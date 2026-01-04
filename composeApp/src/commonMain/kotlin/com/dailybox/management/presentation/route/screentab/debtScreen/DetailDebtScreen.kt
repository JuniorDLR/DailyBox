package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.animation.animateContentSize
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.model.DetailDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtItem
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtUIState
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtsField
import com.dailybox.management.presentation.route.screentab.debtScreen.model.HandledButtonDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.borderCard
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.modalDangerButtonBackground
import com.dailybox.management.presentation.route.shared.ConfirmationDialog
import com.dailybox.management.util.NumberFormatter
import com.dailybox.management.util.ToastManager
import com.dailybox.management.util.ToastDurationType
import org.koin.compose.koinInject


@Composable
fun DetailDebtScreen(
    debtViewModel: DebtViewModel,
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    debtId: DetailDebt? = null
) {
    val toastManager: ToastManager = koinInject()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    Box(modifier = Modifier.fillMaxSize()) {
        DetailDebtBody(
            idDebt = debtId,
            onBackClick = onBackClick,
            debtViewModel = debtViewModel,
            designTokens = designTokens,
            toastManager = toastManager
        )
    }
}

@Composable
fun DetailDebtBody(
    debtViewModel: DebtViewModel,
    onBackClick: () -> Unit,
    designTokens: DesignTokens,
    idDebt: DetailDebt? = null,
    toastManager: ToastManager
) {
    val debtUIState by debtViewModel.debtUIState.collectAsState()
    val isLoading = debtUIState.processState == ProcessState.Loading

    val successMessage = debtUIState.successMessage
    
    if (successMessage != null) {
        LaunchedEffect(successMessage) {
              toastManager.showToast(
                message = successMessage,
                toastDurationType = ToastDurationType.SHORT
            )
        }
    }

    LaunchedEffect(idDebt) {
        debtViewModel.restoreToField(idDebt = idDebt)
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val maxWidth = maxWidth
        // Layout optimizado (Tablas lado a lado) solo si hay mucho espacio (> 1000dp)
        // De lo contrario se vería muy pequeño como indicó el usuario.
        val useSideBySide = maxWidth >= 1000.dp

        HandledCustomScreen(
            title = "Detalles del Moroso",
            content = {
                if (useSideBySide) {
                     item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                             Box(modifier = Modifier.weight(1f)) {
                                 Column {
                                    DebtHistorySection()
                                    UnpaidSalesSection(
                                        debtUIState = debtUIState,
                                        designTokens = designTokens,
                                        debtViewModel = debtViewModel
                                    )
                                 }
                             }
                             
                             Box(modifier = Modifier.weight(1f)) {
                                 Column {
                                     ContainerSection()
                                     ContainerDebtsSection(
                                         debtUIState = debtUIState,
                                         designTokens = designTokens,
                                         debtViewModel = debtViewModel
                                     )
                                 }
                             }
                        }
                    }
                } else {
                     // Mobile / Tablet Portrait Layout (Stacked)
                    item {
                        UnpaidSalesSection(
                            debtUIState = debtUIState,
                            designTokens = designTokens,
                            debtViewModel = debtViewModel
                        )
                    }
                }
            },
            onBackClick = onBackClick,
            contentHeader = {
                val headerModifier = if (useSideBySide) {
                     Modifier.widthIn(max = 800.dp).align(Alignment.Center)
                } else {
                     Modifier.fillMaxWidth()
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Column(
                         modifier = headerModifier,
                         horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DetailDebtHeader(
                            debtUIState = debtUIState,
                            designTokens = designTokens,
                            onClick = {
                                debtViewModel.showDialog(handledButtonDebt = HandledButtonDebt.EDIT)
                            },
                            onPayAllClick = {
                                debtViewModel.onPayAllClicked()
                            }
                        )

                        if (!useSideBySide) {
                             if (debtUIState.debtDetail.containerDebts.isNotEmpty()) {
                                ContainerSection()
                                ContainerDebtsSection(
                                    debtUIState = debtUIState,
                                    designTokens = designTokens,
                                    debtViewModel = debtViewModel
                                )
                            }
                            DebtHistorySection()
                        }
                    }
                }
            },
            designTokens = designTokens,
        )
    }


    when (debtUIState.handleButtonDebt) {
        HandledButtonDebt.IDL -> {}
        HandledButtonDebt.ADD -> {}
        HandledButtonDebt.EDIT -> {
            UpsertDebtDialog(
                isUpdate = true,
                onDismissRequest = {
                    debtViewModel.showDialog(handledButtonDebt = HandledButtonDebt.DISMISS)
                },
                name = debtUIState.debtsFields.firstName,
                onNameChange = { newValue ->
                    debtViewModel.onValueChanged(
                        newValue = newValue,
                        field = DebtsField.FIRST_NAME
                    )
                },
                lastName = debtUIState.debtsFields.lastName,
                onLastNameChange = { newValue ->
                    debtViewModel.onValueChanged(
                        newValue = newValue,
                        field = DebtsField.LAST_NAME
                    )
                },
                onConfirm = {
                    debtViewModel.upsertDebt(isUpdate = true) {
                        debtViewModel.showDialog(handledButtonDebt = HandledButtonDebt.DISMISS)
                    }
                },
                onCancel = {
                    debtViewModel.showDialog(handledButtonDebt = HandledButtonDebt.DISMISS)
                },
                isLoading = isLoading,
                nameError = debtUIState.debtsFields.firstNameError,
                lastNameError = debtUIState.debtsFields.lastNameError,
                designTokens = designTokens
            )
        }

        HandledButtonDebt.DISMISS -> {}
        HandledButtonDebt.PAY_SINGLE -> {
            ConfirmationDialog(
                title = "Confirmar pago",
                text = "¿Estás seguro de que deseas marcar este producto como pagado?",
                onConfirm = {
                    debtViewModel.payDebt()
                },
                onDismiss = {
                    debtViewModel.showDialog(HandledButtonDebt.DISMISS)
                }
            )
        }

        HandledButtonDebt.PAY_ALL -> {
            ConfirmationDialog(
                title = "Confirmar pago total",
                text = "¿Estás seguro de que deseas marcar todas las deudas activas como pagadas?",
                onConfirm = {
                    debtViewModel.payAllDebts()
                },
                onDismiss = {
                    debtViewModel.showDialog(HandledButtonDebt.DISMISS)
                }
            )
        }

        HandledButtonDebt.RETURN_CONTAINER -> {
            ConfirmationDialog(
                title = "Devolver Envase",
                text = "¿Confirmas que el cliente ha devuelto este envase?",
                onConfirm = {
                    debtViewModel.returnContainer()
                },
                onDismiss = {
                    debtViewModel.showDialog(HandledButtonDebt.DISMISS)
                }
            )
        }
    }

    if (debtUIState.debtDetail.showFullHistory) {
        FullDebtHistoryDialog(
            debtViewModel = debtViewModel,
            onDismiss = { debtViewModel.closeFullHistory() },
            onPayClicked = { item -> debtViewModel.onPaySingleClicked(item) },
            designTokens = designTokens
        )
    }

    if (debtUIState.debtDetail.showFullContainers) {
        FullContainerHistoryDialog(
            containerDebts = debtUIState.debtDetail.containerDebts,
            isLoading = false,
            endReached = true,
            onLoadMore = { },
            onDismiss = { debtViewModel.closeFullContainers() },
            onReturnClicked = { item -> debtViewModel.onReturnContainerClicked(item) },
            designTokens = designTokens
        )
    }
}

@Composable
fun UnpaidSalesSection(
    debtUIState: DebtUIState,
    designTokens: DesignTokens,
    debtViewModel: DebtViewModel
) {
    if (debtUIState.debtDetail.unpaidSales.items.isNotEmpty()) {
        SharedCardDesign(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(),
            designTokens = designTokens,
        ) {
            TableHeader()
            HorizontalDivider(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(height = 1.dp),
                thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
            )
            val displayedDebts = debtUIState.debtDetail.unpaidSales.items.take(10)

            displayedDebts.forEachIndexed { index, item ->
                TableRow(
                    item = item,
                    onPayClicked = {
                        debtViewModel.onPaySingleClicked(item)
                    }
                )
                if (index < displayedDebts.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.fillMaxWidth().height(1.dp),
                        thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                    )
                }
            }

            if (debtUIState.debtDetail.unpaidSales.items.size > 10) {
                Box(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(onClick = { debtViewModel.openFullHistory() }) {
                        Text("Ver todos (${debtUIState.debtDetail.unpaidSales.items.size})")
                    }
                }
            }

        }
    } else {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Text("Este cliente no tiene historial de deudas.", color = Color.Gray)
        }
    }
}

@Composable
fun ContainerDebtsSection(
    debtUIState: DebtUIState,
    designTokens: DesignTokens,
    debtViewModel: DebtViewModel
) {
     SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
            .padding(top = 8.dp),
        designTokens = designTokens,
    ) {
        ContainerTableHeader()
        HorizontalDivider(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 1.dp),
            thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
        )

        val displayedContainers = debtUIState.debtDetail.containerDebts.take(10)

        displayedContainers.forEachIndexed { index, item ->
            ContainerTableRow(
                item = item,
                onReturnClicked = {
                    debtViewModel.onReturnContainerClicked(item)
                }
            )
            if (index < displayedContainers.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth().height(1.dp),
                    thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                )
            }
        }

        if (debtUIState.debtDetail.containerDebts.size > 10) {
            Box(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                TextButton(onClick = { debtViewModel.openFullContainers() }) {
                    Text("Ver todos (${debtUIState.debtDetail.containerDebts.size})")
                }
            }
        }
    }
}


@Composable
fun DetailDebtHeader(
    designTokens: DesignTokens,
    debtUIState: DebtUIState,
    onClick: () -> Unit,
    onPayAllClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        HeaderCardDetail(
            debtUIState = debtUIState,
            designTokens = designTokens,
            onClick = onClick
        )
        if (debtUIState.debtDetail.activeDebtCount > 0) {
            MarkAllAsPaidButton(onClick = onPayAllClick)
        }
    }
}

@Composable
fun MarkAllAsPaidButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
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

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            PayButton(
                onClick = { onPayClicked(item) }
            )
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
fun HeaderCardDetail(
    designTokens: DesignTokens,
    debtUIState: DebtUIState,
    onClick: () -> Unit,
) {

    val isClient = true
    val activeDebtCount = debtUIState.debtDetail.activeDebtCount
    val totalDebtAmount = debtUIState.debtDetail.totalDebt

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
                        text = debtUIState.debtsFields.fullName,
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
                    onClick = onClick,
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
            } else {
                // Active debt count 0.
                // Show "No active debts" or just hide the danger section?
                // The prompt says "si no tiene deudas, darle a entender al usario que no tiene"
                // If activeDebtCount > 0 show red alert.
                // Else show Green check or something?
                // "Sin deudas activas"
                Row(
                    modifier = Modifier
                        .background(
                            color = Color(0xFF07966a),
                            shape = RoundedCornerShape(size = 10.dp)
                        )
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Sin deudas",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "Sin deudas activas",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}


