package com.dailybox.management.presentation.route.screentab.inventoryScreen.screen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SectionButton
import com.dailybox.management.presentation.route.screentab.inventoryScreen.viewmodel.InventoryViewModel
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.SearchCustomShared
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.backgroundDateContainer
import com.dailybox.management.presentation.theme.backgroundIconDate
import com.dailybox.management.presentation.theme.backgroundIconStock
import com.dailybox.management.presentation.theme.backgroundIconType
import com.dailybox.management.presentation.theme.backgroundStockContainer
import com.dailybox.management.presentation.theme.backgroundTypeContainer
import com.dailybox.management.presentation.theme.borderDateContainer
import com.dailybox.management.presentation.theme.borderStockContainer
import com.dailybox.management.presentation.theme.borderTypeContainer
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.iconDate
import com.dailybox.management.presentation.theme.iconStock
import com.dailybox.management.presentation.theme.iconType
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.textDateAccent
import com.dailybox.management.presentation.theme.textStockAccent
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.calendar
import dailybox.composeapp.generated.resources.ic_cart
import dailybox.composeapp.generated.resources.stacked
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun AddStockScreen(
    inventoryViewModel: InventoryViewModel = koinViewModel(),
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass
) {
    Box(modifier = Modifier) {
        AddStockBody(
            windowSizeClass = windowSizeClass,
            inventoryViewModel = inventoryViewModel,
            onBackClick = onBackClick
        )
    }
}

@Composable
fun AddStockBody(
    onBackClick: () -> Unit,
    inventoryViewModel: InventoryViewModel,
    windowSizeClass: WindowSizeClass
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    HandledCustomScreen(
        title = "Agregar Stock",
        content = {
            item {
                CardStockDesign(designTokens = designTokens)
            }
        },
        onBackClick = onBackClick,
        designTokens = designTokens,
    )
}

@Composable
fun CardStockDesign(designTokens: DesignTokens) {

    val roundedCornerShape =
        RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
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
            SearchCustomShared(
                title = "Producto",
                designTokens = designTokens,
            )
            SectionStockAndMovements(designTokens)
            MovementType(designTokens)
            SectionAmountCase(designTokens)
            TotalPrice(designTokens)
            SectionButton(
                isTwoButton = false,
                designTokens = designTokens,
                buttonText = "Guardar Stock"
            )
        }
    }

}


@Composable
fun TotalPrice(designTokens: DesignTokens) {
    CustomOutlinedTextField(
        textFieldData = TextFieldData(
            modifier = Modifier.fillMaxWidth(),
            value = "",
            text = "Precio compra total ($)",
            placeholder = "0.00",
            onValueChange = {},
            isLoading = false,
            warningError = null,
            designTokens = designTokens
        )
    )
}

@Composable
fun SectionAmountCase(designTokens: DesignTokens) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.contentSpacing)
    ) {
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Cantidad comprada",
                placeholder = "Ej: 5",
                onValueChange = {},
                isLoading = false,
                warningError = null,
                designTokens = designTokens
            )
        )
        CustomOutlinedTextField(
            textFieldData = TextFieldData(
                modifier = Modifier.weight(weight = 1f),
                value = "",
                text = "Unidad comprada",
                placeholder = "Cajilla",
                onValueChange = {},
                isLoading = true,
                warningError = null,
                designTokens = designTokens
            )
        )

    }
}

@Composable
fun SectionStockAndMovements(designTokens: DesignTokens) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
            )

    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.contentSpacing),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.Start
        ) {
            SectionSM(
                title = "Stock Disponible",
                description = "0",
                lastItem = "Unidades",
                painter = painterResource(resource = Res.drawable.stacked),
                textColor = textStockAccent,
                iconTint = iconStock,
                backgroundIcon = backgroundIconStock,
                backgroundContainer = backgroundStockContainer,
                borderContainer = borderStockContainer,
                designTokens = designTokens
            )
            SectionSM(
                title = "Fecha de movimiento",
                description = "16/08/2025",
                lastItem = "Hoy",
                painter = painterResource(resource = Res.drawable.calendar),
                textColor = textDateAccent,
                iconTint = iconDate,
                backgroundIcon = backgroundIconDate,
                backgroundContainer = backgroundDateContainer,
                borderContainer = borderDateContainer,
                designTokens = designTokens
            )


        }
    }
}

@Composable
fun MovementType(designTokens: DesignTokens) {
    SectionSM(
        title = "Tipo",
        description = "Compra a Proveedor",
        lastItem = null,
        painter = painterResource(resource = Res.drawable.ic_cart),
        textColor = Color.Transparent,
        iconTint = iconType,
        backgroundIcon = backgroundIconType,
        backgroundContainer = backgroundTypeContainer,
        borderContainer = borderTypeContainer,
        designTokens = designTokens
    )
}

@Composable
fun SectionSM(
    title: String,
    description: String,
    lastItem: String?,
    painter: Painter,
    textColor: Color,
    iconTint: Color,
    backgroundIcon: Color,
    backgroundContainer: Color,
    borderContainer: Color,
    designTokens: DesignTokens,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = backgroundContainer,
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            )
            .border(
                width = 1.dp,
                color = borderContainer,
                shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            )

    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.contentSpacing),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalItemSpacing)
        ) {
            IconDesign(
                backgroundIcon = backgroundIcon,
                painter = painter,
                iconTint = iconTint,
                designTokens = designTokens
            )

            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing),
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = title,
                    color = Color.Black,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = description,
                    color = Color.Gray,
                    fontWeight = FontWeight.Medium,
                    fontSize = designTokens.typography.supportingContentFontSize,
                    fontFamily = FontFamily.SansSerif
                )
            }

            if (lastItem != null) {
                Box(
                    modifier = Modifier
                        .background(
                            color = backgroundIcon,
                            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                        )
                        .padding(all = designTokens.spacing.contentSpacing),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = lastItem,
                        color = textColor,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = designTokens.typography.supportingContentFontSize
                    )
                }
            }
        }
    }
}

@Composable
fun IconDesign(
    backgroundIcon: Color,
    painter: Painter,
    iconTint: Color,
    designTokens: DesignTokens
) {
    Box(
        modifier = Modifier.size(size = designTokens.components.sizeBox)
            .background(
                color = backgroundIcon,
                shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing)
            )
            .padding(all = designTokens.spacing.contentSpacing),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            painter = painter,
            contentDescription = "Stock",
            tint = iconTint,
            modifier = Modifier.size(size = designTokens.components.dashboardIconSize)
        )
    }
}

