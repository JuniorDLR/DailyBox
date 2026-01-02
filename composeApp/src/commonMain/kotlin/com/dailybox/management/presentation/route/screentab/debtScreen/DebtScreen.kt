package com.dailybox.management.presentation.route.screentab.debtScreen


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import androidx.compose.material3.CircularProgressIndicator
import com.dailybox.management.domain.debt.model.DebtUI
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.InfoCard
import com.dailybox.management.presentation.route.shared.InfoCardData
import com.dailybox.management.presentation.route.shared.SharedSearchBar
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.DetailDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtCounts
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtUIState
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtsField
import com.dailybox.management.presentation.route.screentab.debtScreen.model.HandledButtonDebt
import com.dailybox.management.presentation.route.screentab.debtScreen.model.SelectedChipDebt
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.SelectedCard
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_alert
import dailybox.composeapp.generated.resources.ic_all
import dailybox.composeapp.generated.resources.ic_check
import dailybox.composeapp.generated.resources.ic_debt
import org.jetbrains.compose.resources.painterResource
import androidx.compose.foundation.layout.size


@Composable
fun DebtScreen(
    mainViewModel: MainViewModel,
    debtViewModel: DebtViewModel,
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    Box(modifier = modifier) {
        DebtBody(
            debtViewModel = debtViewModel,
            mainViewModel = mainViewModel,
            designTokens = designTokens,
            windowSizeClass = windowSizeClass
        )
    }

}


@Composable
fun DebtBody(
    debtViewModel: DebtViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    windowSizeClass: WindowSizeClass
) {

    val debtUIState by debtViewModel.debtUIState.collectAsState()
    val totalDebtCounts by debtViewModel.totalDebtCounts.collectAsState()
    val isLoading = debtUIState.processState == ProcessState.Loading
    val isTablet = windowSizeClass.widthSizeClass == WindowWidthSizeClass.Medium || 
                   windowSizeClass.widthSizeClass == WindowWidthSizeClass.Expanded
    val debtListState = rememberLazyListState()

    LaunchedEffect(debtListState) {
        snapshotFlow { debtListState.layoutInfo.visibleItemsInfo }
            .map { it.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .filter { index ->
                val uiState = debtUIState
                index != -1 && index >= uiState.debtorList.items.size - 5 && !uiState.debtorList.endReached && !uiState.debtorList.isLoading
            }
            .collect {
                debtViewModel.loadNextDebtors()
            }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = designTokens.spacing.cardPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
    ) {

        if (isTablet) {
            DebtStatsHeader(
                debtCounts = totalDebtCounts,
                designTokens = designTokens
            )
        }

        FilterDebt(
            debtUIState = debtUIState,
            debtViewModel = debtViewModel,
            designTokens = designTokens
        )

        LazyColumn(
            state = debtListState,
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            items(
                items = debtUIState.debtorList.items,
                key = { it.idDebt }) { item ->
                when (debtUIState.selectedChipDebt) {
                    SelectedChipDebt.CONTAINER_DEBT -> {
                        CardContainerDebtDesign(
                            item = item,
                            mainViewModel = mainViewModel,
                            debtViewModel = debtViewModel,
                            designTokens = designTokens
                        )
                    }
                    else -> {
                        CardDebtDesign(
                            item = item,
                            mainViewModel = mainViewModel,
                            debtViewModel = debtViewModel,
                            designTokens = designTokens
                        )
                    }
                }
            }

            if (debtUIState.debtorList.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }
        }

    }




    when (debtUIState.handleButtonDebt) {
        HandledButtonDebt.IDL -> {}
        HandledButtonDebt.RETURN_CONTAINER -> {}
        HandledButtonDebt.ADD -> {
            UpsertDebtDialog(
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
                    debtViewModel.upsertDebt {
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

        HandledButtonDebt.EDIT -> {}
        HandledButtonDebt.DISMISS -> {}
        HandledButtonDebt.PAY_SINGLE -> {}
        HandledButtonDebt.PAY_ALL -> {}
    }


}

@Composable
fun FilterDebt(
    debtUIState: DebtUIState,
    debtViewModel: DebtViewModel,
    designTokens: DesignTokens
) {
    Column(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.Start
    ) {
        SharedSearchBar(
            placeholder = "Buscar por nombre...",
            query = debtUIState.searchName,
            onQueryChange = { newValue ->
                debtViewModel.onValueChanged(
                    newValue = newValue,
                    field = DebtsField.SEARCH
                )
            },
            designTokens = designTokens
        )
        FilterChipDebt(
            debtUIState = debtUIState,
            debtViewModel = debtViewModel,
            designTokens = designTokens
        )
    }


}

@Composable
fun UpsertDebtDialog(
    onDismissRequest: () -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    isLoading: Boolean = false,
    nameError: String? = null,
    lastNameError: String? = null,
    designTokens: DesignTokens,
    isUpdate: Boolean = false
) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            usePlatformDefaultWidth = false,
            dismissOnClickOutside = false
        )
    ) {

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = designTokens.spacing.dialogPadding)
                .background(
                    color = Color.White,
                    shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
                )
                .padding(all = designTokens.spacing.dialogPadding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isUpdate) "Editar Moroso" else "Agregar Moroso",
                    fontFamily = FontFamily.SansSerif,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    modifier = Modifier.weight(weight = 1f)
                )
                IconButton(onClick = onDismissRequest) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Cerrar Diálogo",
                        tint = Color.Gray
                    )
                }
            }

            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = name,
                    text = "Nombre",
                    placeholder = "Ingrese el nombre",
                    onValueChange = onNameChange,
                    isLoading = isLoading,
                    warningError = nameError,
                    designTokens = designTokens
                )
            )

            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = lastName,
                    text = "Apellido",
                    placeholder = "Ingrese el apellido",
                    onValueChange = onLastNameChange,
                    isLoading = isLoading,
                    warningError = lastNameError,
                    designTokens = designTokens,
                    imeAction = ImeAction.Done
                )
            )

            SectionButton(
                buttonText = if (isUpdate) "Editar Moroso" else "Agregar Moroso",
                onCancel = onCancel,
                onConfirm = onConfirm,
                isLoading = isLoading,
                isTwoButton = false,
                designTokens = designTokens,
            )
        }
    }
}


@Composable
fun CardDebtDesign(
    debtViewModel: DebtViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    item: DebtUI
) {

    val hasMonetaryDebts = item.activeDebts > 0
    val hasContainerDebts = item.containerDebts > 0
    val hasAnyDebts = hasMonetaryDebts || hasContainerDebts

    val badgeText = when {
        hasMonetaryDebts -> item.activeDebts.toString()
        hasContainerDebts -> item.containerDebts.toString()
        else -> null
    }

    val iconRes = when {
        hasMonetaryDebts -> Res.drawable.ic_alert
        hasContainerDebts -> Res.drawable.ic_alert
        else -> null
    }

    val label = when {
        !hasAnyDebts -> "Sin movimientos"
        hasMonetaryDebts -> "Deudas activas"
        hasContainerDebts -> "Envases pendientes"
        else -> "Sin movimientos"
    }

    val value = when {
        hasMonetaryDebts -> item.totalDebt.toString()
        hasContainerDebts -> item.containerDebts.toString()
        else -> null
    }

    InfoCard(
        data = InfoCardData(
            title = "${item.firstName} ${item.lastName}",
            badgeText = badgeText,
            label = label,
            value = value,
            iconRes = iconRes,
            selectedCard = SelectedCard.DEBT,
            isActiveDebts = hasMonetaryDebts,
            containerDebts = item.containerDebts
        ),
        onDoubleTap = {
            debtViewModel.enableUpdate(isUpdate = true)
            mainViewModel.navigateTo(route = DetailDebt(idDebt = item.idDebt))
        }, designTokens = designTokens,
        onTap = {

        }
    )
}

@Composable
fun CardContainerDebtDesign(
    debtViewModel: DebtViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    item: DebtUI
) {
    val hasContainerDebts = item.containerDebts > 0

    InfoCard(
        data = InfoCardData(
            title = "${item.firstName} ${item.lastName}",
            badgeText = if (hasContainerDebts) item.containerDebts.toString() else null,
            label = if (hasContainerDebts) "Envases pendientes" else "Sin envases",
            value = if (hasContainerDebts) item.containerDebts.toString() else null,
            iconRes = if (hasContainerDebts) Res.drawable.ic_alert else null,
            selectedCard = SelectedCard.DEBT,
            isActiveDebts = false,
            containerDebts = item.containerDebts
        ),
        onDoubleTap = {
            debtViewModel.enableUpdate(isUpdate = true)
            mainViewModel.navigateTo(route = DetailDebt(idDebt = item.idDebt))
        },
        designTokens = designTokens,
        onTap = { }
    )
}

@Composable
fun FilterChipDebt(
    debtUIState: DebtUIState,
    debtViewModel: DebtViewModel,
    designTokens: DesignTokens
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(designTokens.spacing.horizontalSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            ChipDesign(
                label = "Todos",
                selected = debtUIState.selectedChipDebt == SelectedChipDebt.ALL,
                leadingIcon = painterResource(resource = Res.drawable.ic_all),
                designTokens = designTokens,
                onClick = {
                    debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.ALL)
                }
            )
        }
        item {
            ChipDesign(
                selected = debtUIState.selectedChipDebt == SelectedChipDebt.ACTIVE,
                designTokens = designTokens,
                label = "Deudas activas",
                onClick = {
                    debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.ACTIVE)
                },
                leadingIcon = painterResource(resource = Res.drawable.ic_debt),
            )
        }
        item {
            ChipDesign(
                selected = debtUIState.selectedChipDebt == SelectedChipDebt.WITHOUT_DEBT,
                label = "Sin deudas",
                designTokens = designTokens,
                onClick = {
                    debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.WITHOUT_DEBT)
                },
                leadingIcon = painterResource(resource = Res.drawable.ic_check),
            )
        }
        item {
            ChipDesign(
                selected = debtUIState.selectedChipDebt == SelectedChipDebt.CONTAINER_DEBT,
                label = "Con Envases",
                designTokens = designTokens,
                onClick = {
                    debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.CONTAINER_DEBT)
                },
                leadingIcon = painterResource(resource = Res.drawable.ic_alert),
            )
        }

    }
}

@Composable
fun DebtStatsHeader(
    debtCounts: DebtCounts,
    designTokens: DesignTokens
) {
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(designTokens.spacing.horizontalSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        item {
            StatCard(
                title = "Total",
                count = debtCounts.total,
                iconRes = Res.drawable.ic_all, // Assuming you have a generic icon or similar
                color = Color(0xFF1976D2), // Blue
                designTokens = designTokens
            )
        }
        item {
            StatCard(
                title = "Con deudas",
                count = debtCounts.active,
                iconRes = Res.drawable.ic_debt,
                color = Color(0xFFD32F2F), // Red
                designTokens = designTokens
            )
        }
        item {
            StatCard(
                title = "Envases",
                count = debtCounts.containerPending,
                iconRes = Res.drawable.ic_alert,
                color = Color(0xFFE65100), // Orange
                designTokens = designTokens
            )
        }
         item {
            StatCard(
                title = "Sin deudas",
                count = debtCounts.withoutDebt,
                iconRes = Res.drawable.ic_check,
                color = Color(0xFF388E3C), // Green
                designTokens = designTokens
            )
        }
    }
}


@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    title: String,
    count: Int,
    iconRes: org.jetbrains.compose.resources.DrawableResource,
    color: Color,
    designTokens: DesignTokens
) {
    Card(
        modifier = modifier.padding(vertical = 4.dp), // Add padding for shadow
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFEEEEEE))
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .background(color = color.copy(alpha = 0.1f), shape = RoundedCornerShape(8.dp))
                    .padding(8.dp)
            ) {
                 Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
            }
           
            Column {
                Text(
                    text = title,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Normal,
                    color = Color.Gray
                )
                Text(
                    text = count.toString(),
                    fontSize = designTokens.typography.headerTitleFontSize, // Slightly smaller or same
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
            }
        }
    }
}
