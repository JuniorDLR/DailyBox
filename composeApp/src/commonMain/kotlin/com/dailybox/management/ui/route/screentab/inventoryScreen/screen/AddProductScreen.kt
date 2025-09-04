package com.dailybox.management.ui.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductError
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.ui.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.ui.route.shared.CustomOutlinedTextField
import com.dailybox.management.ui.route.shared.TextFieldData
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.getAppDesignTokens
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dollar
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddProductScreen(
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    widthSizeClass: WindowWidthSizeClass
) {
    Box(modifier = Modifier.fillMaxSize()) {
        AddProductBody(
            widthSizeClass = widthSizeClass,
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick,
        )
    }
}

@Composable
fun AddProductBody(
    inventoryViewModel: InventoryViewModel,
    onBackClick: () -> Unit,
    widthSizeClass: WindowWidthSizeClass
) {

    val productUIState by inventoryViewModel.productUIState.collectAsState()
    val isLoading = productUIState.productError == ProductError.Loading
    val designTokens = getAppDesignTokens(widthSizeClass = widthSizeClass)


    HandledCustomScreen(
        title = "Agregar producto",
        content = {
            item {
                CardProductDesign(
                    inventoryViewModel = inventoryViewModel,
                    productUIState = productUIState,
                    isLoading = isLoading,
                    designTokens = designTokens
                )
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens
    )

}

@Composable
fun CardProductDesign(
    productUIState: ProductUIState,
    isLoading: Boolean,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {

    val roundedCornerShape = RoundedCornerShape(size = 16.dp)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White, shape = roundedCornerShape)
            .border(width = 1.dp, color = Color.Transparent, shape = roundedCornerShape),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(height = 10.dp)
                .background(
                    color = loginButtonBackground,
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HeaderCardProduct()
            CardBody(
                inventoryViewModel = inventoryViewModel,
                productUIState = productUIState,
                isLoading = isLoading,
                designTokens = designTokens
            )

        }

    }

}

@Composable
fun CardBody(
    productUIState: ProductUIState,
    isLoading: Boolean,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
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



        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.fillMaxWidth(),
                value = productUIState.amountOfCase,
                isLoading = isLoading,
                keyboardType = KeyboardType.Number,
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

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(color = 0XFFf7fffb),
                    shape = RoundedCornerShape(size = 16.dp)
                )
                .border(
                    width = 1.dp,
                    color = Color(color = 0XFFe3fbee),
                    shape = RoundedCornerShape(size = 16.dp)
                )
                .padding(all = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(space = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Start
                ) {
                    Icon(
                        painter = painterResource(resource = Res.drawable.ic_dollar),
                        contentDescription = "Precio",
                        tint = Color.White,
                        modifier = Modifier.size(size = 35.dp).background(
                            color = splashBackground,
                            shape = RoundedCornerShape(size = 10.dp)
                        )
                    )
                    Spacer(modifier = Modifier.width(width = 10.dp))
                    Column {
                        Text(
                            text = "Información de Precios",
                            fontSize = 16.sp,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold
                        )
                        Text(text = "Establece los precios de venta", color = Color.Gray)
                    }
                }

                CustomOutlinedTextField(
                    textFieldData = TextFieldData(
                        modifier = Modifier.fillMaxWidth(),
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
                        modifier = Modifier.fillMaxWidth(),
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

        ButtonSharedLS(
            modifier = Modifier.fillMaxWidth(),
            buttonText = "Agregar Producto",
            onClicked = {
                inventoryViewModel.savedProduct {}
            },
            isLoading = productUIState.productError == ProductError.Loading,
            designTokens = designTokens
        )
    }
}

/*@ComposableÇ
fun LongerSection() {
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

}*/

@Composable
fun HeaderCardProduct() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Información del Producto",
            fontSize = 20.sp,
            color = Color.Black,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Completa todo los campos requeridos",
            color = Color.Gray,
            fontSize = 17.sp,
            fontWeight = FontWeight.W300
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)

    }
}


