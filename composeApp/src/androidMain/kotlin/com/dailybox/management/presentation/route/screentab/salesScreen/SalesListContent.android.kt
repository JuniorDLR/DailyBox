package com.dailybox.management.presentation.route.screentab.salesScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.model.DetailSalesRoute
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.EmptyContent
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.ErrorContent
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.LoadingContent
import com.dailybox.management.presentation.route.screentab.salesScreen.viewmodel.SalesViewModel
import com.dailybox.management.presentation.route.shared.InfoCard
import com.dailybox.management.presentation.route.shared.InfoCardData
import com.dailybox.management.presentation.route.shared.SelectedCard
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.splashBackground
import com.dailybox.management.util.DateUtils
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_sales

@Composable
actual fun SalesListContent(
    salesViewModel: SalesViewModel,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    headerContent: @Composable () -> Unit
) {
    val lazyPagingItems = salesViewModel.salesPagingFlow.collectAsLazyPagingItems()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = designTokens.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            headerContent()
        }

        when (lazyPagingItems.loadState.refresh) {
            is LoadState.Loading -> {
                item {
                    LoadingContent()
                }
            }
            is LoadState.Error -> {
                val e = lazyPagingItems.loadState.refresh as LoadState.Error
                item {
                    ErrorContent(
                        title = e.error.message ?: "Ocurrió un error al cargar las ventas.",
                        designTokens = designTokens
                    )
                }
            }
            is LoadState.NotLoading -> {
                if (lazyPagingItems.itemCount == 0) {
                     item {
                        EmptyContent(
                            designTokens = designTokens,
                            title = "No hay ventas registradas aún."
                        )
                    }
                } else {
                    items(
                        count = lazyPagingItems.itemCount,
                        key = lazyPagingItems.itemKey { it.sale.id }
                    ) { index ->
                        val saleWithClient = lazyPagingItems[index]
                        if (saleWithClient != null) {
                            val sale = saleWithClient.sale
                            val firstName = saleWithClient.clientFirstName ?: ""
                            val lastName = saleWithClient.clientLastName ?: ""
                            val fullName = if (sale.isCredit) {
                                "$firstName $lastName".trim()
                            } else null

                            val cardData = InfoCardData(
                                id = sale.id,
                                title = formatCordobas(sale.totalSale),
                                badgeText = if (sale.isCredit) "Crédito" else "Contado",
                                label = "Fecha:",
                                value = DateUtils.formatDateTimeSpanish(sale.saleDate),
                                extraValue = fullName,
                                iconRes = Res.drawable.ic_sales,
                                selectedCard = SelectedCard.SALE,
                                isActiveDebts = false
                            )

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(modifier = Modifier.widthIn(max = 600.dp)) {
                            InfoCard(
                                data = cardData,
                                onDoubleTap = {
                                    cardData.id?.let { id ->
                                        mainViewModel.navigateTo(
                                            route = DetailSalesRoute(idSale = id)
                                        )
                                    }
                                },
                                designTokens = designTokens
                            )
                        }
                    }
                        }
                    }

                    if (lazyPagingItems.loadState.append is LoadState.Loading) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(designTokens.spacing.cardPadding),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    color = splashBackground
                                )
                            }
                        }
                    }
                    
                    if (lazyPagingItems.loadState.append is LoadState.Error) {
                         // Optional: Handle append error (retry button, etc.)
                         item {
                            ErrorContent(
                                title = "Error al cargar más ventas.",
                                designTokens = designTokens
                            )
                        }
                    }
                }
            }
        }
    }
}
