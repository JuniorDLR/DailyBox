package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ChipMovement
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.MovementUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.shared.ChipDesign
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.SearchCustomShared
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.SharedSearchBar
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.calendar
import dailybox.composeapp.generated.resources.ic_filter
import dailybox.composeapp.generated.resources.ic_inbox_empty
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InventoryMovementScreen(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    windowSizeClass: WindowSizeClass
) {
    Box(
        modifier = Modifier,
        contentAlignment = Alignment.Center
    ) {
        InventoryMovementBody(
            windowSizeClass = windowSizeClass,
            onBackClick = onBackClick,
            inventoryViewModel = inventoryViewModel
        )
    }
}

@Composable
fun InventoryMovementBody(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass
) {

    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)

    HandledCustomScreen(
        title = "Movimientos de Inventario",
        content = {
            item {
                RecordMovement(
                    designTokens = designTokens,
                    movementUIState = inventoryUIState.movementUiState,
                    inventoryViewModel = inventoryViewModel
                )
            }

            item {
                ResultMovement()
            }
            item {
                EmptyFilter(
                    title = "No hay movimientos registrados",
                    designTokens = designTokens
                )
            }

            item {
                MovementDesign(designTokens = designTokens)
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens,
    )
}


@Composable
fun ResultMovement() {

}


@Composable
fun RecordMovement(
    movementUIState: MovementUIState,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {

    var showDialog by remember { mutableStateOf(value = false) }
    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth(),
        designTokens = designTokens,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                Column(modifier = Modifier.weight(weight = 1f)) {
                    Text(
                        text = "Historial de Movimientos",
                        fontSize = designTokens.typography.headerTitleFontSize,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.SansSerif
                    )
                    Text(
                        text = "Mostrando 3 de 3 movimientos",
                        fontSize = designTokens.typography.supportingContentFontSize,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif
                    )
                }

                IconButton(onClick = {
                    showDialog = !showDialog
                }) {
                    Image(
                        painter = painterResource(resource = Res.drawable.ic_filter),
                        contentDescription = "Filtro",
                        colorFilter = ColorFilter.tint(color = loginButtonBackground),
                        modifier = Modifier.size(size = designTokens.components.iconCardSize)
                    )
                }

            }
            SharedSearchBar(
                placeholder = "Buscar por producto,descripcion o ID...",
                query = "",
                onQueryChange = {},
                designTokens = designTokens
            )
            FilterOption(
                movementUIState = movementUIState,
                inventoryViewModel = inventoryViewModel,
                designTokens = designTokens
            )


        }

    }

    if (showDialog) {
        DialogMovement(
            designTokens = designTokens,
            onDismissRequest = {
                showDialog = false
            })
    }
}

@Composable
fun DialogMovement(onDismissRequest: () -> Unit, designTokens: DesignTokens) {
    Dialog(
        onDismissRequest = onDismissRequest, properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        ), content = {
            Column(
                modifier = Modifier
                    .padding(horizontal = 24.dp)
                    .fillMaxWidth()
                    .background(color = Color.White, shape = RoundedCornerShape(size = 16.dp))
                    .padding(all = 22.dp),
                verticalArrangement = Arrangement.spacedBy(space = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                HeaderMovement(onClick = onDismissRequest)
                SectionDate(designTokens)
                SearchCustomShared(
                    title = "Producto",
                    placeholder = "Todos...",
                    designTokens = designTokens
                )
                SearchCustomShared(
                    title = "Tipo de Movimiento",
                    placeholder = "Todos...",
                    designTokens = designTokens
                )
                SectionButton(
                    onCancel = onDismissRequest,
                    designTokens = designTokens,
                    buttonText = "Aplicar"
                )

            }
        })
}

@Composable
fun SectionDate(designTokens: DesignTokens) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
    ) {
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Desde",
                placeholder = "dd/mm/aaaa",
                onValueChange = {},
                isLoading = false,
                warningError = null,
                trailingIcon = painterResource(resource = Res.drawable.calendar),
                designTokens = designTokens
            )
        )
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Hasta",
                placeholder = "dd/mm/aaaa",
                onValueChange = {},
                isLoading = false,
                warningError = null,
                trailingIcon = painterResource(resource = Res.drawable.calendar),
                designTokens = designTokens
            )
        )
    }
}

@Composable
fun HeaderMovement(onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Filtros de Movimientos",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            modifier = Modifier.weight(weight = 1f)
        )

        Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Cerrar",
            tint = Color.Gray,
            modifier = Modifier.size(size = 30.dp).clickable(onClick = onClick)
        )
    }
}

@Composable
fun FilterOption(
    movementUIState: MovementUIState,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.ALL,
            label = "Todos",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.ALL)
            },
        )
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.SALES,
            label = "Ventas",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.SALES)
            },
        )
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.PURCHASE,
            label = "Compras",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.PURCHASE)
            },
        )
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.ADJUST,
            label = "Ajustes",
            designTokens = designTokens,
            onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.ADJUST)
            },
        )
    }

}

@Composable
fun MovementDesign(designTokens: DesignTokens) {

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
            ProductAndUnit(designTokens = designTokens)
            DetailUnitAndDate(designTokens = designTokens)
        }
    }
}

@Composable
fun DetailUnitAndDate(designTokens: DesignTokens) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(modifier = Modifier.weight(weight = 1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)) {
                Text(
                    text = "Venta",
                    fontSize = designTokens.typography.bodyFontSize,
                    color = Color.Gray,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "•",
                    fontSize = designTokens.typography.bodyFontSize,
                    color = Color.Gray,
                )
                Text(
                    text = "Venta mostrador",
                    fontSize = designTokens.typography.bodyFontSize,
                    color = Color.Gray,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
        Text(
            text = "6/9/2025, 19:40:37",
            fontWeight = FontWeight.Normal,
            fontSize = designTokens.typography.bodyFontSize,
            color = Color.Gray,
            fontFamily = FontFamily.SansSerif
        )
    }
}


@Composable
fun ProductAndUnit(designTokens: DesignTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            modifier = Modifier.weight(weight = 1f),
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
        ) {
            Text(
                text = "Café Americano",
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = Color.Black,
                fontFamily = FontFamily.SansSerif
            )
            Box(
                modifier = Modifier
                    .background(
                        color = Color(0xFFE0E0E0),
                        shape = RoundedCornerShape(size = 5.dp)
                    ).padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "Venta #999",
                    fontSize = designTokens.typography.textSmall,
                    color = Color(0xFF757575),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
        Box {
            Text(
                text = "-3 unidades",
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = Color.Red,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}

@Composable
fun EmptyFilter(
    title: String,
    designTokens: DesignTokens
) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.dialogPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.ic_inbox_empty),
                contentDescription = "Vacio",
                modifier = Modifier.size(size = designTokens.components.iconCardSize),
                colorFilter = ColorFilter.tint(color = Color.Gray)
            )
            Spacer(modifier = Modifier.height(height = designTokens.spacing.dialogItemPaddingVertical))
            Text(
                text = title,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            )
        }
    }

}