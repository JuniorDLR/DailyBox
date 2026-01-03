package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.dailybox.management.presentation.route.screentab.debtScreen.model.DebtItem
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
actual fun FullDebtHistoryContent(
    debtViewModel: DebtViewModel,
    designTokens: DesignTokens,
    onPayClicked: (DebtItem) -> Unit,
    modifier: Modifier
) {
    val unpaidPagingItems = debtViewModel.unpaidSalesPagingFlow.collectAsLazyPagingItems()
    val listState = rememberLazyListState()

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp)
    ) {
        items(
            count = unpaidPagingItems.itemCount,
            key = unpaidPagingItems.itemKey { it.saleId }
        ) { index ->
            val item = unpaidPagingItems[index]
            if (item != null) {
                TableRow(
                    item = item,
                    onPayClicked = onPayClicked
                )
                HorizontalDivider(
                    modifier = Modifier.fillMaxWidth().height(1.dp),
                    thickness = DividerDefaults.Thickness, color = Color(0xFFE5E7EB)
                )
            }
        }

        when (val state = unpaidPagingItems.loadState.refresh) {
            is LoadState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is LoadState.Error -> {
                item {
                    Column(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = "Error: ${state.error.message}")
                        TextButton(onClick = { unpaidPagingItems.retry() }) { Text("Reintentar") }
                    }
                }
            }
            else -> {}
        }

        when (unpaidPagingItems.loadState.append) {
            is LoadState.Loading -> {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(16.dp), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
            }
            is LoadState.Error -> {
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Text(text = "Error al cargar más")
                        TextButton(onClick = { unpaidPagingItems.retry() }) { Text("Reintentar") }
                    }
                }
            }
            else -> {}
        }
    }
}
