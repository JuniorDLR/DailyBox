package com.dailybox.management.ui.route.screentab.debtScreen

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.dailybox.management.ui.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents.HandledInventory
import org.koin.compose.viewmodel.koinViewModel


@Composable
fun DetailDebtScreen(
    debtViewModel: DebtViewModel = koinViewModel(),
    onBackClick: () -> Unit
) {

    Box(modifier = Modifier.fillMaxSize()) {
        DetailDebtBody(
            debtViewModel = debtViewModel,
            onBackClick = onBackClick
        )
    }
}

@Composable
fun DetailDebtBody(debtViewModel: DebtViewModel, onBackClick: () -> Unit) {

    HandledInventory(
        title = "Detalles del Moroso",
        onBackClick = onBackClick,
        content = {
            item {  }
        }
    )
}