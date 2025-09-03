package com.dailybox.management.ui.route.screentab.inventoryScreen.sharedComponents

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabData
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.ProductCardActions
import com.dailybox.management.ui.route.screentab.inventoryScreen.screen.TypeDesign
import com.dailybox.management.ui.route.shared.SharedCardDesign
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.bottomNavBackground
import com.dailybox.management.ui.theme.splashBackground


@Composable
fun ActionButton(
    text: String,
    backgroundColor: Color,
    onClick: () -> Unit
) {
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        border = BorderStroke(width = 1.dp, color = Color.Transparent),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(size = 8.dp)
    ) {
        Text(text = text)
    }
}

@Composable
fun SharedInfo(
    item: TabData,
    modifier: Modifier
) {
    Column(
        modifier = modifier
    ) {
        when (item) {
            is TabData.WithProduct -> {
                Text(
                    text = item.productName,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black
                )
                Text(
                    text = item.volume,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.W600,
                    color = Color.Gray
                )
                TypeDesign(
                    type = "1",
                    price = "1.50"
                )
                TypeDesign(
                    type = "12",
                    price = "15.00"
                )
            }

            is TabData.WithStock -> {
                Text(text = item.name, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "Stock: ${item.stockAvailable} disponibles",
                    fontSize = 14.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun SharedCardHeader(
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalAlignment = Alignment.CenterVertically, content = content
    )
}

@Composable
fun SharedImage(
    background: Color,
    painter: Painter,
    tint: Color? = null,
    imageSize: Dp = 30.dp,
    isOnlyImage: Boolean = false

) {
    if (!isOnlyImage) {
        Box(
            modifier = Modifier
                .size(size = 45.dp)
                .background(
                    color = background,
                    shape = RoundedCornerShape(size = 10.dp)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = "Icono",
                modifier = Modifier.size(imageSize),
                colorFilter = tint?.let { ColorFilter.tint(it) }
            )

        }
    } else {
        Image(
            painter = painter,
            contentDescription = "Icono",
            modifier = Modifier.size(imageSize),
            colorFilter = tint?.let { ColorFilter.tint(it) }
        )
    }
}

@Composable
fun SharedCard(
    isExpanded: Boolean? = false,
    content: @Composable ColumnScope.() -> Unit,
    onDelete: () -> Unit = {},
    onEdit: () -> Unit = {},
    designTokens: DesignTokens
) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens,
    ) {
        Column {
            content()
            ProductCardActions(
                isExpanded = isExpanded == true,
                onDelete = onDelete,
                onEdit = onEdit,
            )
        }
    }

}

@Composable
fun <T> SharedList(
    items: List<T>,
    key: (item: T) -> Any,
    modifier: Modifier = Modifier,
    itemContent: @Composable (item: T) -> Unit

) {
    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp)
    ) {
        items(
            items = items,
            key = key
        ) { item ->
            itemContent(item)

        }
    }
}

@Composable
fun SharedTabRow(
    selectedTabIndex: Int,
    tabs: @Composable () -> Unit
) {
    TabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = Modifier
            .fillMaxWidth()
            .background(color = Color.White, shape = RoundedCornerShape(10.dp))
            .border(
                width = 1.dp,
                color = Color.Gray.copy(alpha = 0.4f),
                shape = RoundedCornerShape(10.dp)
            )
            .padding(all = 5.dp),
        containerColor = Color.White,
        indicator = { tabPositions -> },
        divider = {},
        tabs = tabs
    )
}

@Composable
fun TabShared(
    selected: Boolean,
    onClick: () -> Unit,
    text: String,
) {

    Tab(
        modifier = Modifier
            .height(height = 35.dp)
            .background(
                color = if (selected) splashBackground else Color.White,
                shape = RoundedCornerShape(size = 10.dp)
            ),
        selected = selected,
        onClick = onClick,
        text = { Text(text = text) },
        selectedContentColor = Color.White,
        unselectedContentColor = Color.Gray,
    )

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HandledCustomScreen(
    title: String,
    content: LazyListScope.() -> Unit,
    onBackClick: () -> Unit,
    contentBody: (@Composable () -> Unit)? = null,
    designTokens: DesignTokens,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = title, fontSize = designTokens.components.topAppBarTitleSize) },
                modifier = Modifier.fillMaxWidth(),
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Retroceder"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = bottomNavBackground,
                    scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = appBackgroundColor
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            contentPadding = PaddingValues(all = 16.dp)
        ) {
            contentBody?.let {
                item {
                    it.invoke()
                }
            }
            content()
        }

    }
}


@Composable
fun SectionButton(
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {},
    isLoading: Boolean = false,
    isTwoButton: Boolean = true,
    designTokens: DesignTokens
) {

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(designTokens.spacing.verticalCardContentSpacing)
    ) {
        if (isTwoButton) {
            ButtonSharedLS(
                modifier = Modifier.weight(weight = 1f),
                buttonText = "Cancelar",
                onClicked = onCancel,
                isLoading = isLoading,
                isCancel = true,
                designTokens = designTokens
            )
        }
        ButtonSharedLS(
            modifier = Modifier.weight(weight = 1f),
            buttonText = "Guardar",
            onClicked = onConfirm,
            isLoading = isLoading,
            designTokens = designTokens
        )
    }
}
