package com.dailybox.management.ui.route.screentab.salesScreen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.ui.route.screentab.salesScreen.model.DetailModel
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.getAppDesignTokens
import com.dailybox.management.ui.theme.loginButtonBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_calendar
import dailybox.composeapp.generated.resources.ic_credit_card
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_profile
import org.jetbrains.compose.resources.painterResource

@Composable
fun DetailSalesScreen(onBackClick: () -> Unit, widthSizeClass: WindowWidthSizeClass) {


    val designTokens = getAppDesignTokens(widthSizeClass = widthSizeClass)
    val list = listOf(
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
        DetailModel(
            title = "Coca Cola 1L",
            amount = 1,
            unit = "500ml. Unidad",
            totalPrice = 9.9,
            price = 15.80
        ),
    )

    HandledCustomScreen(
        title = "Detalles de Venta",
        content = {
            item {
                ProductsSold(list = list,designTokens=designTokens)
            }
            item { TotalPriceCard(designTokens = designTokens) }
        },
        onBackClick = onBackClick,
        contentBody = {
            ContentDesign(designTokens=designTokens)
        }, designTokens = designTokens
    )
}

@Composable
fun TotalPriceCard(designTokens: DesignTokens) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
        containerColor = Color(color = 0XFFf1fcf4),
        borderStroke = loginButtonBackground,
        content = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(all = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Total de la venta",
                        color = Color.Black,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$47.40",
                        color = loginButtonBackground,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )

                }

            }

        },
        designTokens =designTokens
    )
}

@Composable
fun ProductsSold(list: List<DetailModel>, designTokens: DesignTokens) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp), content = {
            HeaderDetail()
            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(height = 400.dp).padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                content = {
                    itemsIndexed(
                        items = list
                    ) { index, model ->
                        ItemSummary(model)
                        if (index < list.lastIndex) {
                            HorizontalDivider(
                                modifier = Modifier.fillMaxWidth().height(1.dp),
                                thickness = DividerDefaults.Thickness,
                                color = Color(0xFFE5E7EB)
                            )
                        }

                    }

                })
        },
        designTokens = designTokens
    )
}


@Composable
fun HeaderDetail() {
    Row(
        modifier = Modifier.fillMaxWidth().padding(all = 16.dp),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
            painter = painterResource(resource = Res.drawable.ic_inventory),
            contentDescription = "Caja",
            modifier = Modifier.size(size = 30.dp),
            colorFilter = ColorFilter.tint(color = loginButtonBackground)
        )
        Spacer(modifier = Modifier.width(width = 8.dp))
        Text(
            text = "Productos Vendidos",
            color = Color.Black,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp
        )

    }
}

@Composable
fun ItemSummary(model: DetailModel) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 5.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SummaryRow(isColumn = true, model = model)
        SummaryRow(isColumn = false, model = model)
    }

}

@Composable
fun SummaryRow(
    isColumn: Boolean = false, model: DetailModel
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        if (isColumn) {
            Column {
                Text(
                    text = model.title,
                    color = Color.Black,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = model.unit,
                    color = Color.Gray,
                    fontSize = 15.sp,
                )
            }

            Text(
                text = "$${model.totalPrice}",
                color = Color.Black,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )

        } else {
            Text(
                text = "Cantidad: ${model.amount}",
                color = Color.Gray,
                fontSize = 15.sp,
            )
            Text(
                text = "Precio unitario: ${model.price}",
                color = Color.Gray,
                fontSize = 15.sp,
            )
        }
    }
}

@Composable
fun ContentDesign(designTokens: DesignTokens) {

    SharedCardDesign(
        modifier = Modifier.fillMaxWidth()
            .padding(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 10.dp),
        borderStroke = loginButtonBackground,
        content = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$15.80",
                        fontSize = 22.sp,
                        color = Color.Black,
                        fontWeight = FontWeight.Bold
                    )

                    Box(
                        modifier = Modifier.background(
                            color = loginButtonBackground, shape = RoundedCornerShape(size = 8.dp)
                        ).padding(all = 8.dp)
                    ) {
                        Text(
                            text = "Contado",
                            color = Color.White,
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                ChildContent(
                    title = "Fecha:",
                    value = "24/10/2023",
                    painter = painterResource(resource = Res.drawable.ic_calendar)
                )
                ChildContent(
                    title = "Client:",
                    value = "Juan Pérez",
                    painter = painterResource(resource = Res.drawable.ic_profile)
                )
                ChildContent(
                    title = "Tipo:",
                    value = "Contado",
                    painter = painterResource(resource = Res.drawable.ic_credit_card)
                )


            }
        },
        designTokens = designTokens
    )

}

@Composable
fun ChildContent(
    title: String,
    value: String,
    painter: Painter,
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
            modifier = Modifier.size(size = 20.dp)
        )
        Spacer(modifier = Modifier.width(width = 8.dp))
        Text(
            text = title, color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Normal
        )
        Text(
            text = value, color = Color.Gray, fontSize = 15.sp, fontWeight = FontWeight.Normal
        )

    }
}