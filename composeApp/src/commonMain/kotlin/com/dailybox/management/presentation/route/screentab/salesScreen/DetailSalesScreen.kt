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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.dailybox.management.data.relations.SaleWithClient
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.LoadingContent
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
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
import kotlinx.datetime.LocalDateTime
import org.jetbrains.compose.resources.painterResource
import org.koin.compose.viewmodel.koinViewModel

private fun formatDateTimeToSpanish(dateTime: LocalDateTime): String {
    val day = dateTime.dayOfMonth.toString().padStart(2, '0')
    val month = dateTime.monthNumber.toString().padStart(2, '0')
    val year = dateTime.year
    val hour = if (dateTime.hour > 12) dateTime.hour - 12 else if (dateTime.hour == 0) 12 else dateTime.hour
    val minute = dateTime.minute.toString().padStart(2, '0')
    val amPm = if (dateTime.hour >= 12) "PM" else "AM"
    
    return "$day/$month/$year $hour:$minute $amPm"
}

@Composable
fun DetailSalesScreen(
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    saleId: Long,
    salesViewModel: SalesViewModel = koinViewModel()
) {

    LaunchedEffect(saleId) {
        salesViewModel.loadSaleDetails(saleId)
    }

    val salesUIState by salesViewModel.salesUIState.collectAsState()
    val selectedSale = salesUIState.selectedSale
    val detailsList = salesUIState.selectedSaleDetails

    if (selectedSale == null) {
        LoadingContent()
    } else {
        Box(modifier = Modifier.fillMaxSize()) {
            DetailSalesBody(
                onBackClick = onBackClick,
                windowSizeClass = windowSizeClass,
                sale = selectedSale,
                list = detailsList
            )
        }
    }

}

@Composable
fun DetailSalesBody(
    onBackClick: () -> Unit,
    windowSizeClass: WindowSizeClass,
    sale: SaleWithClient,
    list: List<DetailWithProduct>
) {

    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val deviceConfiguration = DeviceConfiguration.fromWindowSizeClass(windowSizeClass = windowSizeClass)


    when (deviceConfiguration) {
        DeviceConfiguration.MOBILE_PORTRAIT,
        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE -> {
            HandledCustomScreen(
                title = "Detalles de Venta",
                content = {
                    item { ProductsSold(list = list, designTokens = designTokens) }
                    item { TotalPriceCard(total = sale.sale.totalSale, designTokens = designTokens) }
                    item { ActionButtonDetail() }
                },
                onBackClick = onBackClick,
                contentHeader = {
                    ContentDesign(
                        sale = sale,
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
                    item { TotalPriceCard(total = sale.sale.totalSale, designTokens = designTokens) }
                    item { ActionButtonDetail() }
                },
                onBackClick = onBackClick,
                contentHeader = {
                    ContentDesign(
                        sale = sale,
                        designTokens = designTokens
                    )
                },
                designTokens = designTokens,

                )
        }

        DeviceConfiguration.DESKTOP -> {

            HandledCustomScreen(
                title = "Detalles de Venta",
                onBackClick = onBackClick,
                designTokens = designTokens,
                content = {
                    item { SectionLandscape(sale = sale, list = list, designTokens = designTokens) }
                    item { TotalPriceCard(total = sale.sale.totalSale, designTokens = designTokens) }
                    item { ActionButtonDetail() }
                }
            )


        }
    }
}

@Composable
fun SectionLandscape(
    sale: SaleWithClient,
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
                sale = sale,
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
fun ActionButtonDetail() {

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
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .height(height = 400.dp)
                .padding(all = designTokens.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            itemsIndexed(
                items = list
            ) { index, model ->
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
                    text = model.productName,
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
    sale: SaleWithClient,
    designTokens: DesignTokens
) {

    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth(),
        borderStroke = loginButtonBackground,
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
                    text = "$${sale.sale.totalSale}",
                    fontSize = designTokens.typography.headerTitleFontSize,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                )

                Box(
                    modifier = Modifier
                        .background(
                            color = loginButtonBackground,
                            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                        )
                        .padding(all = designTokens.spacing.contentSpacing),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Text(
                        text = if (sale.sale.isCredit) "Crédito" else "Contado",
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = designTokens.typography.supportingContentFontSize
                    )
                }
            }

            ChildContent(
                title = "Fecha:",
                value = formatDateTimeToSpanish(sale.sale.saleDate),
                painter = painterResource(resource = Res.drawable.ic_calendar),
                designTokens = designTokens
            )
            val clientName = if (sale.clientFirstName != null && sale.clientLastName != null) {
                "${sale.clientFirstName} ${sale.clientLastName}"
            } else {
                "Público General"
            }
            ChildContent(
                title = "Client:",
                value = clientName,
                painter = painterResource(resource = Res.drawable.ic_profile),
                designTokens = designTokens
            )
            ChildContent(
                title = "Tipo:",
                value = if (sale.sale.isCredit) "Crédito" else "Contado",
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
            text = value,
            color = Color.Gray,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.SansSerif
        )

    }
}