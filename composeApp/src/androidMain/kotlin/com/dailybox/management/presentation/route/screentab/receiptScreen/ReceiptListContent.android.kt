package com.dailybox.management.presentation.route.screentab.receiptScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.presentation.route.shared.SharedEmptyState
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.splashBackground
import com.dailybox.management.util.DateUtils
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.unit.dp


@Composable
actual fun ReceiptListContent(
    viewModel: ReceiptViewModel,
    designTokens: DesignTokens,
    onAdd: () -> Unit,
    onEdit: (com.dailybox.management.data.entities.ExpenseEntity) -> Unit,
    onBackClick: () -> Unit,
    headerContent: @Composable () -> Unit
) {
    val lazyPagingItems = viewModel.receiptPagingFlow.collectAsLazyPagingItems()
    val receiptUIState by viewModel.receiptUIState.collectAsState()

    HandledCustomScreen(
        title = "Historial de Gastos",
        onBackClick = onBackClick,
        contentHeader = { headerContent() },
        designTokens = designTokens,
        showFloating = true,
        onAdd = onAdd,
        actions = {
            Box(
                modifier = Modifier
                    .padding(end = 16.dp)
                    .border(
                        width = 1.dp,
                        color = splashBackground,
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    )
                    .background(
                        color = splashBackground.copy(alpha = 0.05f),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
                    )
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                 Column(
                     horizontalAlignment = Alignment.End
                 ) {
                     Text(
                         text = "Total gastos",
                         fontSize = designTokens.typography.textSmall,
                         color = splashBackground,
                         fontWeight = FontWeight.SemiBold
                     )
                     Text(
                         text = "$${receiptUIState.dataState.totalAmount}",
                         fontSize = designTokens.typography.bodyFontSize,
                         color = splashBackground,
                         fontWeight = FontWeight.Bold
                     )
                 }
            }
        },
        content = {
            when (lazyPagingItems.loadState.refresh) {
                is LoadState.Loading -> {
                    item { LoadingIndicator(designTokens) }
                }

                is LoadState.Error -> {}
                is LoadState.NotLoading -> {
                    if (lazyPagingItems.itemCount == 0) {
                        item {
                            SharedEmptyState(
                                title = "Aún no tienes gastos.",
                                designTokens = designTokens
                            )
                        }
                    } else {
                        // Total item removed from here

                        items(
                            count = lazyPagingItems.itemCount,
                            key = lazyPagingItems.itemKey { it.id }
                        ) { index ->
                            val expense = lazyPagingItems[index]
                            if (expense != null) {
                                val date = expense.movementDate
                                val formattedDate = DateUtils.formatDateTimeSpanish(date)
                                CenteredContent(designTokens) {
                                    ReceiptItemCard(
                                        modifier = Modifier.fillMaxWidth(),
                                        title = expense.description,
                                        primaryInfo = formattedDate,
                                        secondaryInfo = "$${expense.expenseAmount}",
                                        isHeader = false,
                                        designTokens = designTokens,
                                        onDoubleClick = {
                                            onEdit(expense)
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            if (lazyPagingItems.loadState.append is LoadState.Loading) {
                item { LoadingIndicator(designTokens) }
            }
        }
    )
}

@Composable
private fun LoadingIndicator(designTokens: DesignTokens) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(all = designTokens.spacing.cardPadding),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(color = splashBackground)
    }
}

@Composable
private fun CenteredContent(
    designTokens: DesignTokens,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .let {
                 if (designTokens.isWide) it.widthIn(max = 600.dp) else it
            },
        contentAlignment = Alignment.Center
    ) {
        content()
    }
}
