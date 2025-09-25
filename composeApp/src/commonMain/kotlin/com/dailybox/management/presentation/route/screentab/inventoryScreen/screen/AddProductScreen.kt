package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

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
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductError
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dollar
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun AddProductScreen(
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass
) {
    Box(modifier = Modifier) {
        AddProductBody(
            windowSizeClass = windowSizeClass,
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick,
        )
    }
}

@Composable
fun AddProductBody(
    inventoryViewModel: InventoryViewModel,
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass
) {

    val productUIState by inventoryViewModel.productUIState.collectAsState()
    val isLoading = productUIState.productError == ProductError.Loading
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)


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
        designTokens = designTokens,
    )

}

@Composable
fun CardProductDesign(
    productUIState: ProductUIState,
    isLoading: Boolean,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens
) {

    val roundedCornerShape =
        RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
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
                .padding(all = designTokens.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            HeaderCardProduct(designTokens = designTokens)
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
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing),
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
                warningError = productUIState.productNameError,
                designTokens = designTokens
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
                warningError = productUIState.volumeError,
                designTokens = designTokens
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
                warningError = productUIState.amountOfCaseError,
                designTokens = designTokens
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    color = Color(color = 0XFFf7fffb),
                    shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
                )
                .border(
                    width = 1.dp,
                    color = Color(color = 0XFFe3fbee),
                    shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
                )
                .padding(all = designTokens.spacing.screenPadding),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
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
                        modifier = Modifier
                            .size(size = designTokens.components.sizeBox)
                            .background(
                                color = splashBackground,
                                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                            )
                    )
                    Spacer(modifier = Modifier.width(width = 10.dp))
                    Column {
                        Text(
                            text = "Información de Precios",
                            fontSize = designTokens.typography.bodyFontSize,
                            color = Color.Black,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.SansSerif
                        )
                        Text(
                            text = "Establece los precios de venta",
                            color = Color.Gray,
                            fontWeight = FontWeight.Normal,
                            fontSize = designTokens.typography.supportingContentFontSize,
                            fontFamily = FontFamily.SansSerif,
                        )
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
                        warningError = productUIState.unitPriceError,
                        designTokens = designTokens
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
                        warningError = productUIState.casePriceError,
                        designTokens = designTokens
                    )
                )


            }

        }

        ButtonSharedLS(
            modifier = Modifier.fillMaxWidth(),
            buttonText = "Guardar Producto",
            onClicked = {
                inventoryViewModel.savedProduct {}
            },
            isLoading = productUIState.productError == ProductError.Loading,
            designTokens = designTokens
        )
    }
}

@Composable
fun HeaderCardProduct(designTokens: DesignTokens) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Información del Producto",
            fontSize = designTokens.typography.headerTitleFontSize,
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
        Text(
            text = "Completa todo los campos requeridos",
            color = Color.Gray,
            fontSize = designTokens.typography.supportingContentFontSize,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.SansSerif
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, color = DividerDefaults.color)

    }
}


