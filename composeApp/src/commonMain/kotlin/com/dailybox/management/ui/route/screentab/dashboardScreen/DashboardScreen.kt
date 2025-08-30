package com.dailybox.management.ui.route.screentab.dashboardScreen


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.theme.dashboardCardBrush
import com.dailybox.management.ui.theme.inputIconErrorColor
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dashboard
import dailybox.composeapp.generated.resources.ic_debt
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_sales
import org.jetbrains.compose.resources.painterResource


@Composable
fun DashboardScreen(modifier: Modifier, widthSizeClass: WindowWidthSizeClass) {

    Box(modifier = modifier) {
        DashboardBody(widthSizeClass = widthSizeClass)
    }

}

@Composable
fun DashboardBody(widthSizeClass: WindowWidthSizeClass) {
    val height = 180.dp

    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item { DailySalesCard() }
        item { WeeklySalesAndProductsRow(height) }
        item { DebtorsCard() }
    }
}

@Composable
fun DailySalesCard() {
    CardDesign(
        backgroundBrush = dashboardCardBrush,
        header = {
            HeaderTrailingIcon(
                title = "Ventas del Día",
                icon = painterResource(Res.drawable.ic_dashboard),
                titleColor = Color.White,
                iconTint = Color.White.copy(alpha = 0.9f)
            )
        },
        content = {
            ContentPrimaryAndSupporting(
                isDashboard = true,
                primary = "$1,250.00",
                supporting = "Total de 12 ventas hoy",
                primaryColor = Color.White,
                secondaryColor = Color.White.copy(alpha = 0.85f)
            )
        }
    )
}

@Composable
fun WeeklySalesAndProductsRow(height: Dp) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = height),
        horizontalArrangement = Arrangement.spacedBy(space = 12.dp)
    ) {
        Box(modifier = Modifier.weight(weight = 1f)) {
            WeeklySalesCard(height)
        }
        Box(modifier = Modifier.weight(weight = 1f)) {
            ProductsSoldCard(height)
        }
    }
}

@Composable
fun WeeklySalesCard(height: Dp) {
    CardDesign(
        containerColor = Color.White,
        height = height,
        header = {
            HeaderLeadingIcon(
                title = "Ventas Semanales",
                icon = painterResource(Res.drawable.ic_sales),
                tint = splashBackground
            )
        },
        content = {
            ContentPrimaryAndSupporting(
                primary = "$4,500",
                supporting = "Comparado con la semana anterior",
                primaryColor = Color(0xFF111827),
                secondaryColor = Color(0xFF6B7280)
            )
        }
    )
}

@Composable
fun ProductsSoldCard(height: Dp) {
    CardDesign(
        containerColor = Color.White,
        height = height,
        header = {
            HeaderLeadingIcon(
                title = "Productos vendidos",
                icon = painterResource(resource = Res.drawable.ic_inventory),
                tint = Color(color = 0xFFFF6B35),
            )
        },
        content = {
            ContentPrimaryAndSupporting(
                primary = "145",
                supporting = "Este mes",
                primaryColor = Color(color = 0xFF111827),
                secondaryColor = Color(color = 0xFF6B7280)
            )
        }
    )
}

@Composable
fun DebtorsCard() {
    CardDesign(
        containerColor = Color.White,
        header = {
            HeaderLeadingIcon(
                title = "Morosos",
                icon = painterResource(resource = Res.drawable.ic_debt),
                tint = inputIconErrorColor,
            )
            Spacer(Modifier.weight(weight = 1f))
            Text(text = "Total: 5")
        },
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DebtorsLeftColumn(modifier = Modifier.weight(weight = 1f))
                VerticalSeparator(color = Color(color = 0xFFE5E7EB))
                DebtorsRightColumn(modifier = Modifier.weight(weight = 1f))
            }
        }
    )
}

@Composable
fun DebtorsLeftColumn(modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "5",
            color = Color(0xFF111827),
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Pagos pendientes",
            color = Color(0xFF6B7280)
        )
    }
}

@Composable
fun DebtorsRightColumn(modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = "Top 3 Deudores",
            color = Color.Black,
            fontWeight = FontWeight.SemiBold
        )
        TopDebt(name = "Juan Pérez", amount = "$250")
        TopDebt(name = "María López", amount = "$180")
        TopDebt(name = "Carlos Ruíz", amount = "$120")
    }
}


data class SoldProduct(val name: String, val sales: Int)

@Composable
fun TopSellingProductsDialogContent(
    products: List<SoldProduct>,
    onClose: () -> Unit
) {


    val lightGreyBackground = Color(0xFFF8F8F8)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = RoundedCornerShape(16.dp))
            .background(color = MaterialTheme.colorScheme.surface)
            .padding(all = 24.dp)
    ) {

        Text(
            text = "Productos más vendidos",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 250.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp)
        ) {
            items(items = products) { product ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(shape = RoundedCornerShape(8.dp))
                        .background(lightGreyBackground)
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "${product.sales} ventas",
                        color = loginButtonBackground,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
                    )
                }
            }
        }

        ButtonSharedLS(
            modifier = Modifier.fillMaxWidth(),
            buttonText = "Cerrar",
            isLoading = false,
            onClicked = onClose,

        )
    }
}