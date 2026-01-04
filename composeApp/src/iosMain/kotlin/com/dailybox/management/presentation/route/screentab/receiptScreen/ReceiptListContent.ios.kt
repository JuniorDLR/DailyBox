package com.dailybox.management.presentation.route.screentab.receiptScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dailybox.management.data.entities.ExpenseEntity
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.EmptyContent
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.HandledCustomScreen
import com.dailybox.management.presentation.route.screentab.receiptScreen.viewmodel.ReceiptViewModel
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.splashBackground
import com.dailybox.management.util.DateUtils
import kotlinx.coroutines.flow.distinctUntilChanged

@Composable
actual fun ReceiptListContent(
    viewModel: ReceiptViewModel,
    designTokens: DesignTokens,
    onAdd: () -> Unit,
    onEdit: (ExpenseEntity) -> Unit,
    onBackClick: () -> Unit,
    headerContent: @Composable () -> Unit
) {
    val receiptUIState by viewModel.receiptUIState.collectAsState()
    val lazyListState = rememberLazyListState()

    LaunchedEffect(receiptUIState.dataState.items.size) {
        snapshotFlow {
            lazyListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
        }
            .distinctUntilChanged()
            .collect { lastVisibleIndex ->
                val itemsCount = receiptUIState.dataState.items.size
                if (lastVisibleIndex == itemsCount &&
                    !receiptUIState.dataState.endReached &&
                    !receiptUIState.dataState.isLoading &&
                    itemsCount > 0
                ) {
                    viewModel.loadNextItems()
                }
            }
    }

    HandledCustomScreen(
        title = "Historial de Gastos",
        onBackClick = onBackClick,
        contentHeader = { headerContent() },
        designTokens = designTokens,
        showFloating = true,
        onAdd = onAdd,
        listState = lazyListState,
        content = {
            if (receiptUIState.dataState.items.isEmpty() && !receiptUIState.dataState.isLoading) {
                item {
                    EmptyContent(
                        title = "Aún no tienes gastos.",
                        designTokens = designTokens
                    )
                }
            } else {
                item {
                    ReceiptItemCard(
                        modifier = Modifier.fillMaxWidth(),
                        title = "Total gastos",
                        primaryInfo = "$${receiptUIState.dataState.totalAmount}",
                        secondaryInfo = "${receiptUIState.dataState.items.size} gastos",
                        isHeader = true,
                        designTokens = designTokens,
                    )
                }

                items(items = receiptUIState.dataState.items, key = { it.id }) { expense ->
                    val date = expense.movementDate
                    val formattedDate = DateUtils.formatDateTimeSpanish(date)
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

                if (receiptUIState.dataState.isLoading) {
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
            }
        }
    )
}
