package com.dailybox.management.presentation.route.screentab.dashboardScreen


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.dashboardCardBrush
import com.dailybox.management.presentation.theme.inputIconErrorColor
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dashboard
import dailybox.composeapp.generated.resources.ic_debt
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_sales
import org.jetbrains.compose.resources.painterResource
import com.dailybox.management.presentation.route.screentab.dashboardScreen.viewmodel.DashboardViewModel
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.dailybox.management.presentation.route.screentab.dashboardScreen.model.DashboardUiState
import com.dailybox.management.util.NumberFormatter
import com.dailybox.management.domain.debt.model.DebtorSummary
import com.dailybox.management.presentation.route.screentab.dashboardScreen.model.SoldProduct
import com.dailybox.management.util.toTitleCase
import com.dailybox.management.util.capitalizeFirstLetter


@Composable
fun DashboardScreen(
    modifier: Modifier,
    dashboardViewModel: DashboardViewModel,
    designTokens: DesignTokens
) {
    val uiState by dashboardViewModel.uiState.collectAsState()
    
    Box(modifier = modifier) {
        DashboardBody(
            designTokens = designTokens,
            uiState = uiState
        )
    }

}

@Composable
fun DashboardBody(
    designTokens: DesignTokens,
    uiState: DashboardUiState
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = designTokens.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            DailySalesCard(
                designTokens = designTokens,
                total = uiState.dailySalesTotal,
                count = uiState.dailySalesCount
            )
        }
        item { WeeklySalesAndProductsRow(designTokens, uiState) }
        item { DebtorsCard(designTokens = designTokens, uiState = uiState) }
    }
}

@Composable
fun DailySalesCard(
    designTokens: DesignTokens,
    total: Double,
    count: Int
) {
    CardDesign(
        backgroundBrush = dashboardCardBrush,
        header = {
            HeaderTrailingIcon(
                title = "Ventas del Día",
                icon = painterResource(Res.drawable.ic_dashboard),
                titleColor = Color.White,
                iconTint = Color.White.copy(alpha = 0.9f),
                designTokens = designTokens,
                isDailyCard = true
            )
        },
        content = {
            ContentPrimaryAndSupporting(
                isDashboard = true,
                primary = "C$ " + NumberFormatter.formatCurrency(total),
                supporting = "Total de $count ventas hoy",
                primaryColor = Color.White,
                secondaryColor = Color.White.copy(alpha = 0.85f),
                designTokens = designTokens
            )
        },
        designTokens = designTokens

    )
}

@Composable
fun WeeklySalesAndProductsRow(
    designTokens: DesignTokens,
    uiState: DashboardUiState
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height = designTokens.components.dashboardCardHeight),
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalItemSpacing)
    ) {
        WeeklySalesCard(
            modifier = Modifier.weight(weight = 1f),
            designTokens = designTokens,
            total = uiState.weeklySalesTotal
        )
        ProductsSoldCard(
            modifier = Modifier.weight(weight = 1f),
            designTokens = designTokens,
            count = uiState.monthlyProductsSold
        )
    }
}


@Composable
fun WeeklySalesCard(
    modifier: Modifier,
    designTokens: DesignTokens,
    total: Double
) {
    CardDesign(
        modifier = modifier,
        containerColor = Color.White,
        height = designTokens.components.dashboardCardHeight,
        header = {
            HeaderLeadingIcon(
                title = "Ventas Semanales",
                icon = painterResource(Res.drawable.ic_sales),
                tint = splashBackground,
                designTokens = designTokens
            )
        },
        content = {
            ContentPrimaryAndSupporting(
                primary = "C$ " + NumberFormatter.formatCurrency(total),
                supporting = "Esta semana",
                primaryColor = Color(0xFF111827),
                secondaryColor = Color(0xFF6B7280),
                designTokens = designTokens,
            )
        },
        designTokens = designTokens
    )
}

@Composable
fun ProductsSoldCard(
    modifier: Modifier,
    designTokens: DesignTokens,
    count: Int
) {
    CardDesign(
        modifier = modifier,
        containerColor = Color.White,
        height = designTokens.components.dashboardCardHeight,
        header = {
            HeaderLeadingIcon(
                title = "Productos vendidos",
                icon = painterResource(resource = Res.drawable.ic_inventory),
                tint = Color(color = 0xFFFF6B35),
                designTokens = designTokens,
            )
        },
        content = {
            ContentPrimaryAndSupporting(
                primary = count.toString(),
                supporting = "Este mes",
                primaryColor = Color(color = 0xFF111827),
                secondaryColor = Color(color = 0xFF6B7280),
                designTokens = designTokens,

                )
        },
        designTokens = designTokens
    )
}

@Composable
fun DebtorsCard(designTokens: DesignTokens, uiState: DashboardUiState) {
    CardDesign(
        containerColor = Color.White,
        header = {
            HeaderLeadingIcon(
                title = "Morosos",
                icon = painterResource(resource = Res.drawable.ic_debt),
                tint = inputIconErrorColor,
                designTokens = designTokens,
            )
        },
        content = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DebtorsLeftColumn(
                    modifier = Modifier.weight(weight = 1f),
                    designTokens = designTokens,
                    count = uiState.debtorsCount
                )
                VerticalSeparator(
                    color = Color(color = 0xFFE5E7EB),
                    designTokens = designTokens
                )
                DebtorsRightColumn(
                    modifier = Modifier.weight(weight = 1f),
                    designTokens = designTokens,
                    topDebtors = uiState.topDebtors
                )
            }
        },
        designTokens = designTokens,
    )
}

@Composable
fun DebtorsLeftColumn(modifier: Modifier, designTokens: DesignTokens, count: Int) {
    Column(modifier = modifier) {
        Text(
            text = count.toString(),
            color = Color(0xFF111827),
            fontSize = designTokens.typography.dashboardValueFontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif
        )
        Text(
            text = "Pagos pendientes",
            color = Color(0xFF6B7280),
            fontSize = designTokens.typography.bodyFontSize,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
fun DebtorsRightColumn(
    modifier: Modifier,
    designTokens: DesignTokens,
    topDebtors: List<DebtorSummary>
) {
    Column(modifier = modifier) {
        Text(
            text = "Top 3 Deudores",
            color = Color.Black,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 5.dp),
            textAlign = TextAlign.Center
        )
        if (topDebtors.isEmpty()) {
             Text(
                 text = "Sin deudas",
                 color = Color.Gray,
                 modifier = Modifier.fillMaxWidth(),
                 textAlign = TextAlign.Center,
                 fontSize = designTokens.typography.supportingContentFontSize
             )
        } else {
             topDebtors.forEach { debtor ->
                 TopDebt(
                     name = "${debtor.firstName.toTitleCase()} ${debtor.lastName.toTitleCase()}",
                     amount = "C$ " + NumberFormatter.formatCurrency(debtor.totalDebt),
                     designTokens = designTokens
                 )
             }
        }
    }
}



@Composable
fun TopSellingProductsDialogContent(
    products: List<SoldProduct>,
    onClose: () -> Unit,
    designTokens: DesignTokens
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(shape = RoundedCornerShape(designTokens.components.generalRoundedCornerShape))
            .background(Color.White)
            .padding(all = designTokens.spacing.dialogPadding)
    ) {
        Text(
            text = "Productos más vendidos",
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            modifier = Modifier.padding(bottom = 5.dp)
        )

        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 30.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No hay productos vendidos para mostrar",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 400.dp)
                    .padding(bottom = 5.dp),
                verticalArrangement = Arrangement.spacedBy(designTokens.spacing.dialogItemSpacing)
            ) {
                items(items = products) { product ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape))
                            .background(appBackgroundColor)
                            .padding(
                                horizontal = designTokens.spacing.dialogItemPaddingHorizontal,
                                vertical = designTokens.spacing.dialogItemPaddingVertical
                            ),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${product.name} ${product.measure}".capitalizeFirstLetter(),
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
        }
        ButtonSharedLS(
            modifier = Modifier.fillMaxWidth(),
            buttonText = "Cerrar",
            onClicked = onClose,
            isLoading = false,
            designTokens = designTokens
        )
    }
}