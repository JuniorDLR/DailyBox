package com.dailybox.management.ui.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductError
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledInventory
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.TextFieldData
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddProductScreen(
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AddProductBody(
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick,
        )
    }
}

@Composable
fun AddProductBody(inventoryViewModel: InventoryViewModel, onBackClick: () -> Unit) {

    val productUIState by inventoryViewModel.productUIState.collectAsState()
    val isLoading = productUIState.productError == ProductError.Loading


    HandledInventory(
        title = "Agregar producto",
        onBackClick = onBackClick,
        content = {
            item {
                CustomOutlinedTextField(
                    textFieldData = TextFieldData(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.productName,
                        text = "Nombre del Producto",
                        isLoading = isLoading,
                        placeholder = "Eje: Coca cola ",
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueChange(
                                field = ProductField.PRODUCT_NAME,
                                value = newValue
                            )
                        },
                        warningError = productUIState.productNameError
                    )
                )
            }

            item {
                CustomOutlinedTextField(
                    textFieldData = TextFieldData(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.volume,
                        isLoading = isLoading,
                        text = "Medida (ej: 250ml, 1L)",
                        placeholder = "Eje:1L",
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueChange(
                                field = ProductField.VOLUME,
                                value = newValue
                            )
                        },
                        warningError = productUIState.volumeError
                    )
                )
            }

            item {
                CustomOutlinedTextField(
                    textFieldData = TextFieldData(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.amountOfCase,
                        isLoading = isLoading,
                        text = "Cantidad de Unidades por Cajilla",
                        placeholder = "Eje: 12",
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueChange(
                                field = ProductField.AMOUNT_OF_CASE,
                                value = newValue
                            )
                        },
                        warningError = productUIState.amountOfCaseError
                    )
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(space = 10.dp)
                ) {
                    CustomOutlinedTextField(
                        textFieldData = TextFieldData(
                            modifier = Modifier.weight(weight = 1f),
                            value = productUIState.unitPrice,
                            text = "Precio por unidad ($)",
                            isLoading = isLoading,
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { newValue ->
                                inventoryViewModel.onFieldValueChange(
                                    field = ProductField.UNIT_PRICE,
                                    value = newValue
                                )
                            },
                            warningError = productUIState.unitPriceError
                        )
                    )
                    CustomOutlinedTextField(
                        textFieldData = TextFieldData(
                            modifier = Modifier.weight(weight = 1f),
                            value = productUIState.casePrice,
                            text = "Precio por cajilla ($)",
                            isLoading = isLoading,
                            placeholder = "0.00",
                            keyboardType = KeyboardType.Number,
                            onValueChange = { newValue ->
                                inventoryViewModel.onFieldValueChange(
                                    field = ProductField.CASE_PRICE,
                                    value = newValue
                                )
                            },
                            warningError = productUIState.casePriceError
                        )
                    )
                }
            }

            item {
                ButtonSharedLS(
                    modifier = Modifier.fillMaxWidth(),
                    buttonText = "Agregar Producto",
                    onClicked = {
                        inventoryViewModel.savedProduct {}
                    },
                    isLoading = productUIState.productError == ProductError.Loading
                )
            }
        })

}


