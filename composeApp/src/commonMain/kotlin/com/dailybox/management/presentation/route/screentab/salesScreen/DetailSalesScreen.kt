package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.data.relations.DetailWithProduct
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.ConfirmationDialog
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.util.DeviceConfiguration
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_credit_card
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_profile
import org.jetbrains.compose.resources.painterResource
import com.dailybox.management.util.ToastManager
import com.dailybox.management.util.ToastDurationType
import com.dailybox.management.util.capitalizeFirstLetter
import com.dailybox.management.util.toTitleCase
import org.koin.compose.getKoin

@Composable
fun DetailSalesScreen(
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    saleId: Long,
    salesViewModel: SalesViewModel,
    toastManager: ToastManager = getKoin().get(),
    onEditClick: (Long) -> Unit
) {

    val salesUIState by salesViewModel.salesUIState.collectAsState()
    
    LaunchedEffect(saleId) {
        salesViewModel.loadSaleDetails(saleId)
    }

    if (salesUIState.showDeleteDialog) {
        ConfirmationDialog(
            title = "Eliminar Venta",
            text = "¿Está seguro que desea eliminar esta venta? Esta acción revertirá el stock y creará un movimiento de ajuste.",
            onConfirm = {
                salesViewModel.showDeleteDialog(false)
                salesViewModel.deleteSale(saleId) {
                    toastManager.showToast(
                        message = "Venta eliminada",
                        toastDurationType = ToastDurationType.SHORT
                    )
                    onBackClick()
                }
            },
            onDismiss = {
                salesViewModel.showDeleteDialog(false)
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        DetailSalesBody(
            onBackClick = onBackClick,
            onEditClick = { onEditClick(saleId) },
            onDeleteClick = { salesViewModel.showDeleteDialog(true) },
            windowSizeClass = windowSizeClass,
            saleDate = salesUIState.saleDetailData.saleDate,
            clientName = salesUIState.saleDetailData.clientName,
            saleTotal = salesUIState.saleDetailData.saleTotal,
            isCredit = salesUIState.saleDetailData.isCredit,
            list = salesUIState.saleDetailData.saleDetails
        )
    }
}

@Composable
fun DetailSalesBody(
    onBackClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    saleDate: String,
    clientName: String,
    saleTotal: Double,
    isCredit: Boolean,
    list: List<DetailWithProduct>
) {

    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val deviceConfiguration = DeviceConfiguration.fromWindowSizeClass(windowSizeClass = windowSizeClass)
    
    val actions: @Composable () -> Unit = {
        androidx.compose.material3.TextButton(
            onClick = onEditClick,
            border = androidx.compose.foundation.BorderStroke(1.dp, loginButtonBackground),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = "Editar",
                color = loginButtonBackground
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        androidx.compose.material3.TextButton(
            onClick = onDeleteClick,
            border = androidx.compose.foundation.BorderStroke(1.dp, Color.Red),
            shape = RoundedCornerShape(50)
        ) {
            Text(
                text = "Eliminar",
                color = Color.Red
            )
        }
    }


    when (deviceConfiguration) {
        DeviceConfiguration.MOBILE_PORTRAIT,
        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE -> {
            HandledCustomScreen(
                title = "Detalles de Venta",
                actions = { Row { actions() } },
                content = {
                    item { ProductsSold(list = list, designTokens = designTokens) }
                    item { TotalPriceCard(total = saleTotal, designTokens = designTokens) }

                },
                onBackClick = onBackClick,
                contentHeader = {
                    ContentDesign(
                        saleDate = saleDate,
                        clientName = clientName,
                        saleTotal = saleTotal,
                        isCredit = isCredit,
                        designTokens = designTokens
                    )
                },
                designTokens = designTokens,
            )
        }

        DeviceConfiguration.MOBILE_LANDSCAPE -> {


            HandledCustomScreen(
                showScrollToTopButton = true,
                listSize = list.size,
                title = "Detalles de Venta",
                actions = { Row { actions() } },
                content = {
                    items(items = list) { model ->

                        SharedCardDesign(
                            modifier = Modifier.fillMaxWidth(),
                            designTokens = designTokens
                        ) {
                            Box(modifier = Modifier.padding(all = designTokens.spacing.screenPadding)) {
                                ItemSummary(
                                    model = model,
                                    designTokens = designTokens
                                )
                            }
                        }

                    }
                    item { TotalPriceCard(total = saleTotal, designTokens = designTokens) }

                },
                onBackClick = onBackClick,
                contentHeader = {
                    ContentDesign(
                        saleDate = saleDate,
                        clientName = clientName,
                        saleTotal = saleTotal,
                        isCredit = isCredit,
                        designTokens = designTokens
                    )
                },
                designTokens = designTokens,

                )
        }

        DeviceConfiguration.DESKTOP -> {

            HandledCustomScreen(
                title = "Detalles de Venta",
                actions = { Row { actions() } },
                onBackClick = onBackClick,
                designTokens = designTokens,
                content = {
                    item { SectionLandscape(saleDate = saleDate, clientName = clientName, saleTotal = saleTotal, isCredit = isCredit, list = list, designTokens = designTokens) }
                    item { TotalPriceCard(total = saleTotal, designTokens = designTokens) }

                }
            )


        }
    }
}

@Composable
fun SectionLandscape(
    saleDate: String,
    clientName: String,
    saleTotal: Double,
    isCredit: Boolean,
    list: List<DetailWithProduct>,
    designTokens: DesignTokens
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
    ) {
        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .height(height = 250.dp)
        ) {
            ContentDesign(
                saleDate = saleDate,
                clientName = clientName,
                saleTotal = saleTotal,
                isCredit = isCredit,
                designTokens = designTokens,
            )
        }


        Box(
            modifier = Modifier
                .weight(weight = 1f)
                .height(height = 250.dp)
        ) {
            ProductsSold(
                list = list,
                designTokens = designTokens
            )
        }
    }
}



@Composable
fun TotalPriceCard(total: Double, designTokens: DesignTokens) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Color(color = 0XFFf1fcf4),
        borderStroke = loginButtonBackground,
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.screenPadding),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total de la venta",
                    color = Color.Black,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                )
                Text(
                    text = "$${total}",
                    color = Color.Black,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                )

            }

        }
    }
}

@Composable
fun ProductsSold(
    list: List<DetailWithProduct>,
    designTokens: DesignTokens
) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        HeaderDetail(designTokens = designTokens)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 400.dp)
                .verticalScroll(rememberScrollState())
                .padding(all = designTokens.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            list.forEachIndexed { index, model ->
                ItemSummary(
                    model = model,
                    designTokens = designTokens
                )
                if (index < list.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(height = 1.dp),
                        thickness = DividerDefaults.Thickness,
                        color = Color(0xFFE5E7EB)
                    )
                }

            }
        }
    }
}


@Composable
fun HeaderDetail(designTokens: DesignTokens) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = designTokens.spacing.screenPadding),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(resource = Res.drawable.ic_inventory),
            contentDescription = "Caja",
            modifier = Modifier.size(size = designTokens.components.iconCardSize),
            colorFilter = ColorFilter.tint(color = loginButtonBackground)
        )
        Spacer(modifier = Modifier.width(width = designTokens.spacing.horizontalSpacing))
        Text(
            text = "Productos Vendidos",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            fontSize = designTokens.typography.headerTitleFontSize
        )

    }
}

@Composable
fun ItemSummary(
    model: DetailWithProduct,
    designTokens: DesignTokens
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = designTokens.spacing.horizontalSpacing),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.dialogItemPaddingVertical),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SummaryRow(isColumn = true, model = model, designTokens = designTokens)
        SummaryRow(isColumn = false, model = model, designTokens = designTokens)
    }

}

@Composable
fun SummaryRow(
    isColumn: Boolean = false, model: DetailWithProduct, designTokens: DesignTokens
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (isColumn) {
            Column(
                verticalArrangement = Arrangement.spacedBy(space = 8.dp),
            ) {
                Text(
                    text = model.productName.capitalizeFirstLetter(),
                    color = Color.Black,
                    fontSize = designTokens.typography.headerTitleFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = "${model.productMeasure}. ${model.unitType}",
                    color = Color.Gray,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.SansSerif
                )
            }

            Text(
                text = "$${model.detail.total}",
                color = Color.Black,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
            )

        } else {
            Text(
                text = "Cantidad: ${model.detail.quantity}",
                color = Color.Gray,
                fontSize = designTokens.typography.bodyFontSize,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif,
            )
            Text(
                text = "Precio unitario: ${model.detail.unitPrice}",
                color = Color.Gray,
                fontSize = designTokens.typography.bodyFontSize,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif,
            )
        }
    }
}

@Composable
fun ContentDesign(
    saleDate: String,
    clientName: String,
    saleTotal: Double,
    isCredit: Boolean,
    designTokens: DesignTokens
) {

    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth(),
        borderStroke = if (isCredit) Color.Red else loginButtonBackground,
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${saleTotal}",
                    fontSize = designTokens.typography.headerTitleFontSize,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                )

                val badgeBackgroundColor = if (isCredit) Color.Red else loginButtonBackground
                val badgeTextColor = Color.White

                Box(
                    modifier = Modifier
                        .background(
                            color = badgeBackgroundColor,
                            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                        )
                        .padding(all = designTokens.spacing.contentSpacing),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = if (isCredit) "Crédito" else "Contado",
                        color = badgeTextColor,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = designTokens.typography.supportingContentFontSize
                    )
                }
            }

            ChildContent(
                title = "Fecha:",
                value = saleDate,
                painter = painterResource(resource = Res.drawable.ic_calendar),
                designTokens = designTokens
            )
            ChildContent(
                title = "Cliente:",
                value = clientName,
                painter = painterResource(resource = Res.drawable.ic_profile),
                designTokens = designTokens
            )
            ChildContent(
                title = "Tipo:",
                value = if (isCredit) "Crédito" else "Contado",
                painter = painterResource(resource = Res.drawable.ic_credit_card),
                designTokens = designTokens
            )


        }
    }

}

@Composable
fun ChildContent(
    title: String,
    value: String,
    painter: Painter,
    designTokens: DesignTokens,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start
    ) {
        Image(
            painter = painter,
            contentDescription = title,
            colorFilter = ColorFilter.tint(color = Color.Gray),
            modifier = Modifier.size(size = designTokens.components.iconItemSize)
        )
        Spacer(modifier = Modifier.width(width = designTokens.spacing.horizontalSpacing))
        Text(
            text = title,
            color = Color.Gray,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif
        )
        Spacer(modifier = Modifier.width(width = 3.dp))
        Text(
            text = value.toTitleCase(),
            color = Color.Gray,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.SansSerif
        )

    }
}