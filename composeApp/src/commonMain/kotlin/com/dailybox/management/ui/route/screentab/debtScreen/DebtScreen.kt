package com.dailybox.management.ui.route.screentab.debtScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.ChipDesign
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.route.shared.SharedSearchBar
import com.dailybox.management.ui.route.shared.TextFieldData
import com.dailybox.management.ui.route.viewmodel.MainViewModel
import com.dailybox.management.ui.theme.inputIconErrorColor
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_check
import dailybox.composeapp.generated.resources.ic_debt
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun DebtScreen(
    mainViewModel: MainViewModel,
    debtViewModel: DebtViewModel = koinViewModel(),
    modifier: Modifier = Modifier,

    ) {

    Box(modifier = modifier) {
        DebtBody(debtViewModel = debtViewModel, mainViewModel = mainViewModel)
    }

}


@Composable
fun DebtBody(debtViewModel: DebtViewModel, mainViewModel: MainViewModel) {

    val debtUIState by debtViewModel.debtUIState.collectAsState()
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(color = 0XFFf9fbfc),
                    shape = RoundedCornerShape(size = 16.dp)
                )
                .padding(all = 16.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(space = 10.dp)
            ) {
                SharedSearchBar(
                    placeholder = "Buscar por nombre...",
                    query = "",
                    onQueryChange = {})
                FilterChipDebt(debtUIState = debtUIState, debtViewModel = debtViewModel)

            }
        }
        ItemDebt(mainViewModel)
    }

    if (debtUIState.showDialog) {
        AddDebtorDialog(
            onDismissRequest = {
                debtViewModel.showDialog(showDialog = false)
            },
            name = "",
            onNameChange = {

            },
            lastName = "",
            onLastNameChange = {

            },
            onConfirm = {},
            onCancel = {
                debtViewModel.showDialog(showDialog = false)
            },
            isLoading = false,
            nameError = null,
            lastNameError = null
        )
    }

}

@Composable
fun AddDebtorDialog(
    onDismissRequest: () -> Unit,
    name: String,
    onNameChange: (String) -> Unit,
    lastName: String,
    onLastNameChange: (String) -> Unit,
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    isLoading: Boolean = false,
    nameError: String? = null,
    lastNameError: String? = null
) {
    Dialog(
        onDismissRequest = onDismissRequest, properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        )
    ) {

        Column(
            modifier = Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .background(color = Color.White, shape = RoundedCornerShape(size = 12.dp))
                .padding(all = 20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Agregar Moroso",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF333333),
                    modifier = Modifier.weight(1f)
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
                    warningError = nameError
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
                    warningError = lastNameError
                )
            )

            SectionButton(
                onCancel = onCancel,
                onConfirm = onConfirm,
                isLoading = isLoading
            )
        }
    }

}


@Composable
fun ItemDebt(mainViewModel: MainViewModel) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        items(count = 100) {
            CardDebtDesign(mainViewModel)
        }
    }
}

@Composable
fun CardDebtDesign(mainViewModel: MainViewModel) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth()
            .pointerInput(Unit) {
                detectTapGestures(
                    onDoubleTap = {
                        mainViewModel.navigateTo(route = AppScreen.DetailDebtScreen.route)
                    }
                )
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(space = 8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(space = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "María Lopez",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color(0xFF333333)
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                color = inputIconErrorColor,
                                shape = RoundedCornerShape(size = 8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "1 deuda",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row {
                    Text(
                        text = "Total adeudado: ",
                        color = Color(0xFF666666),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Text(
                        text = "$80.50",
                        color = inputIconErrorColor,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Image(
                painter = painterResource(resource = Res.drawable.ic_debt),
                contentDescription = "Warning",
                modifier = Modifier.size(size = 25.dp),
                colorFilter = ColorFilter.tint(color = inputIconErrorColor)
            )
        }
    }
}

@Composable
fun FilterChipDebt(debtUIState: DebtUIState, debtViewModel: DebtViewModel) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ChipDesign(
            label = "Todos",
            selected = debtUIState.selectedChipDebt == SelectedChipDebt.ALL,
            onClick = {
                debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.ALL)
            }
        )
        ChipDesign(
            label = "Deudas activas",
            selected = debtUIState.selectedChipDebt == SelectedChipDebt.ACTIVE,
            leadingIcon = painterResource(resource = Res.drawable.ic_debt),
            onClick = {
                debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.ACTIVE)
            }
        )
        ChipDesign(
            label = "Pagadas",
            selected = debtUIState.selectedChipDebt == SelectedChipDebt.PAID,
            leadingIcon = painterResource(resource = Res.drawable.ic_check),
            onClick = {
                debtViewModel.selectChipDebt(chipDebt = SelectedChipDebt.PAID)
            }
        )

    }
}

