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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.model.UpdateProductRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.HandleProcessField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.splashBackground
import com.dailybox.management.util.ToastDurationType
import com.dailybox.management.util.ToastManager
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dollar
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.getKoin

@Composable
fun AddProductScreen(
    toastManager: ToastManager = getKoin().get(),
    inventoryViewModel: InventoryViewModel,
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    productId: UpdateProductRoute? = null
) {
    Box(modifier = Modifier) {
        AddProductBody(
            windowSizeClass = windowSizeClass,
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick,
            toastManager = toastManager,
            idProduct = productId
        )
    }
}

@Composable
fun AddProductBody(
    inventoryViewModel: InventoryViewModel,
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    toastManager: ToastManager,
    idProduct: UpdateProductRoute? = null
) {

    val inventoryUIState by inventoryViewModel.inventoryUIState.collectAsState()

    val isLoading = inventoryUIState.productUIState.processState == ProcessState.Loading
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val isUpdate = inventoryUIState.productUIState.isUpdate
    val isActionSuccessful = inventoryUIState.productUIState.isActionSuccessful

    LaunchedEffect(isUpdate, idProduct) {
        if (isUpdate && idProduct != null) {
            inventoryViewModel.restoreToField(
                idInventory = idProduct.idProduct,
                field = HandleProcessField.PRODUCT
            )

        }
    }


    HandledCustomScreen(
        title = if (isUpdate) "Editar producto" else "Agregar productos",
        content = {
            item {
                CardProductDesign(
                    inventoryViewModel = inventoryViewModel,
                    productUIState = inventoryUIState.productUIState,
                    isLoading = isLoading,
                    designTokens = designTokens,
                    onBackClick = onBackClick
                )
            }
        },
        onBackClick = {
            inventoryViewModel.setFieldNull(tab = TabField.PRODUCT)
            onBackClick()
        },
        designTokens = designTokens,
    )

    if (isActionSuccessful) {
        toastManager.showToast(
            message = if (isUpdate && idProduct != null) "Producto actualizado" else "Producto agregado",
            toastDurationType = ToastDurationType.SHORT
        )
    }


}

@Composable
fun CardProductDesign(
    productUIState: ProductUIState,
    isLoading: Boolean,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    onBackClick: () -> Unit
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
                designTokens = designTokens,
                onBackClick = onBackClick
            )

        }

    }

}

@Composable
fun CardBody(
    productUIState: ProductUIState,
    isLoading: Boolean,
    inventoryViewModel: InventoryViewModel,
    designTokens: DesignTokens,
    onBackClick: () -> Unit
) {
    val buttonText = if (productUIState.isUpdate) "Editar producto" else "Agregar producto"
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.fillMaxWidth(),
                value = productUIState.productFields.productName,
                text = "Nombre del Producto",
                isLoading = isLoading,
                placeholder = "Eje: Coca cola ",
                warningError = productUIState.productFields.productNameError,
                designTokens = designTokens,
                onValueChange = { newValue ->
                    inventoryViewModel.onFieldValueProductChange(
                        field = ProductField.PRODUCT_NAME,
                        value = newValue
                    )
                },
            )
        )



        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.fillMaxWidth(),
                value = productUIState.productFields.measure,
                isLoading = isLoading,
                text = "Medida (ej: 250ml, 1L)",
                placeholder = "Eje:1L",
                warningError = productUIState.productFields.measureError,
                designTokens = designTokens,
                onValueChange = { newValue ->
                    inventoryViewModel.onFieldValueProductChange(
                        field = ProductField.VOLUME,
                        value = newValue
                    )
                },
            )
        )



        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.fillMaxWidth(),
                value = productUIState.productFields.quantityUnits,
                isLoading = isLoading,
                keyboardType = KeyboardType.Number,
                text = "Cantidad de Unidades por Cajilla",
                placeholder = "Eje: 12",
                warningError = productUIState.productFields.amountOfCaseError,
                designTokens = designTokens,
                onValueChange = { newValue ->
                    inventoryViewModel.onFieldValueProductChange(
                        field = ProductField.AMOUNT_OF_CASE,
                        value = newValue
                    )
                },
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
                        value = productUIState.productFields.unitPrice,
                        text = "Precio por unidad ($)",
                        isLoading = isLoading,
                        placeholder = "0.00",
                        keyboardType = KeyboardType.Number,
                        warningError = productUIState.productFields.unitPriceError,
                        designTokens = designTokens,
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueProductChange(
                                field = ProductField.UNIT_PRICE,
                                value = newValue
                            )
                        },
                    )
                )

                CustomOutlinedTextField(
                    textFieldData = TextFieldData(
                        modifier = Modifier.fillMaxWidth(),
                        value = productUIState.productFields.casePrice,
                        text = "Precio por cajilla ($)",
                        isLoading = isLoading,
                        placeholder = "0.00",
                        keyboardType = KeyboardType.Number,
                        warningError = productUIState.productFields.casePriceError,
                        designTokens = designTokens,
                        isDone = true,
                        imeAction = ImeAction.Done,
                        onClick = {
                            inventoryViewModel.upsertProduct { onBackClick() }
                        },
                        onValueChange = { newValue ->
                            inventoryViewModel.onFieldValueProductChange(
                                field = ProductField.CASE_PRICE,
                                value = newValue
                            )
                        },
                    )
                )


            }

        }

        ButtonSharedLS(
            modifier = Modifier.fillMaxWidth(),
            buttonText = buttonText,
            onClicked = {
                inventoryViewModel.upsertProduct { onBackClick() }
            },
            isLoading = productUIState.processState == ProcessState.Loading,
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


