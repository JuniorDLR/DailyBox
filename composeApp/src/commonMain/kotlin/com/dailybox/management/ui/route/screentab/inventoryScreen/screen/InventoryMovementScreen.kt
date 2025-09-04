package com.dailybox.management.ui.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ChipMovement
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.MovementUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.SearchCustomShared
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.route.shared.SharedSearchBar
import com.dailybox.management.ui.route.shared.TextFieldData
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.getAppDesignTokens
import com.dailybox.management.ui.theme.loginButtonBackground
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
    widthSizeClass: WindowWidthSizeClass
) {
    Box(
        modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center
    ) {
        InventoryMovementBody(
            widthSizeClass = widthSizeClass,
            onBackClick = onBackClick,
            inventoryViewModel = inventoryViewModel
        )
    }
}

@Composable
fun InventoryMovementBody(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    widthSizeClass: WindowWidthSizeClass
) {

    val movementUIState by inventoryViewModel.movementUIState.collectAsState()
    val designTokens = getAppDesignTokens(widthSizeClass = widthSizeClass)

    HandledCustomScreen(
        title = "Movimientos de Inventario",
        content = {
            item {
                ContentMovement(
                    movementUIState = movementUIState,
                    inventoryViewModel = inventoryViewModel,
                    designTokens = designTokens
                )
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens
    )
}

@Composable
fun ContentMovement(
    movementUIState: MovementUIState,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        RecordMovement(
            designTokens = designTokens,
            movementUIState = movementUIState,
            inventoryViewModel = inventoryViewModel
        )
        ResultMovement()
        EmptyFilter()
    }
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
            verticalArrangement = Arrangement.spacedBy(space = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row {
                Column(modifier = Modifier.weight(weight = 1f)) {
                    Text(
                        text = "Historial de Movimientos",
                        fontSize = 20.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Mostrando 3 de 3 movimientos",
                        fontSize = 14.sp,
                        color = Color.Gray,
                        fontWeight = FontWeight.Medium
                    )
                }

                IconButton(onClick = {
                    showDialog = !showDialog
                }) {
                    Image(
                        painter = painterResource(resource = Res.drawable.ic_filter),
                        contentDescription = "Filtro",
                        colorFilter = ColorFilter.tint(color = loginButtonBackground),
                        modifier = Modifier.size(size = 30.dp)
                    )
                }

            }
            SharedSearchBar(
                placeholder = "Buscar por producto,descripcion o ID...",
                query = "",
                onQueryChange = {},
                designTokens = designTokens
            )
            FilterOption(movementUIState, inventoryViewModel)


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
fun FilterOption(movementUIState: MovementUIState, inventoryViewModel: InventoryViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.ALL, onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.ALL)
            }, label = "Todos"
        )
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.SALES, onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.SALES)
            }, label = "Ventas"
        )
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.PURCHASE, onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.PURCHASE)
            }, label = "Compras"
        )
        ChipDesign(
            selected = movementUIState.selectedChipMovement == ChipMovement.ADJUST, onClick = {
                inventoryViewModel.selectChipMovement(chipMovement = ChipMovement.ADJUST)
            }, label = "Ajustes"
        )
    }

}

@Composable
fun ChipDesign(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    leadingIcon: Painter? = null
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = { Text(text = label) },
        shape = RoundedCornerShape(size = 12.dp),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            selectedContainerColor = loginButtonBackground,
            labelColor = Color.Black,
            selectedLabelColor = Color.White
        ),
        border = BorderStroke(
            width = 1.dp, color = Color.Transparent
        ),
        elevation = FilterChipDefaults.filterChipElevation(
            elevation = 2.dp, pressedElevation = 2.dp
        ),
        leadingIcon = if (leadingIcon != null) {
            {
                Image(
                    painter = leadingIcon,
                    contentDescription = "Filter",
                    colorFilter = ColorFilter.tint(color = if (selected) Color.White else Color.Black),
                    modifier = Modifier.size(size = 20.dp)
                )
            }
        } else null
    )
}

@Composable
fun EmptyFilter() {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 26.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.ic_inbox_empty),
                contentDescription = "Vacio",
                modifier = Modifier.size(size = 30.dp),
                colorFilter = ColorFilter.tint(color = Color.Gray)
            )
            Spacer(modifier = Modifier.height(height = 12.dp))
            Text(
                text = "No hay movimientos registrados", color = Color.Gray,
                fontWeight = FontWeight.Medium
            )
        }
    }

}