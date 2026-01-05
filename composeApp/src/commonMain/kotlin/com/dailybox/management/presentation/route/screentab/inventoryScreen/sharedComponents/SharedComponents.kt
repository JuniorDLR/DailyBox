package com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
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
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabData
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.ProductCardActions
import com.dailybox.management.presentation.route.screentab.inventoryScreen.screen.TypeDesign
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.SharedExtendedFab
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.bottomNavBackground
import com.dailybox.management.presentation.theme.splashBackground
import com.dailybox.management.util.capitalizeFirstLetter
import kotlinx.coroutines.launch


@Composable
fun ActionButton(
    text: String,
    backgroundColor: Color,
    onClick: () -> Unit,
    designTokens: DesignTokens
) {
    OutlinedButton(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        border = BorderStroke(width = 1.dp, color = Color.Transparent),
        colors = ButtonDefaults.buttonColors(
            containerColor = backgroundColor,
            contentColor = Color.White
        ),
        shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
    ) {
        Text(text = text, fontWeight = FontWeight.Bold, fontFamily = FontFamily.SansSerif)
    }
}

@Composable
fun SharedInfo(
    item: TabData,
    modifier: Modifier,
    designTokens: DesignTokens
) {

    Column(
        modifier = modifier
    ) {
        when (item) {

            is TabData.WithProduct -> {
                Text(
                    text = item.productNameAndVolume.capitalizeFirstLetter(),
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                    color = Color.Black
                )
                TypeDesign(
                    type = "1",
                    price = item.unitPrice,
                    designTokens = designTokens

                )
                TypeDesign(
                    type = item.quantityPerCase.toString(),
                    price = item.casePrice,
                    designTokens = designTokens
                )
            }

            is TabData.WithStock -> {
                Text(
                    text = item.name.capitalizeFirstLetter(),
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif,
                )
                Text(
                    text = "Stock: ${item.stockAvailable} disponibles",
                    fontSize = designTokens.typography.supportingContentFontSize,
                    color = Color.Gray,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal,
                )
            }
        }
    }
}

@Composable
fun SharedCardHeader(
    designTokens: DesignTokens,
    content: @Composable RowScope.() -> Unit,

    ) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = designTokens.spacing.cardPadding),
        verticalAlignment = Alignment.CenterVertically, content = content
    )
}

@Composable
fun SharedImage(
    background: Color,
    painter: Painter,
    tint: Color? = null,
    isOnlyImage: Boolean = false,
    designTokens: DesignTokens

) {
    if (!isOnlyImage) {
        Box(
            modifier = Modifier
                .size(size = designTokens.components.sizeBox)
                .background(
                    color = background,
                    shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                ),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painter,
                contentDescription = "Icono",
                modifier = Modifier.size(size = designTokens.components.iconItemSize),
                colorFilter = tint?.let { ColorFilter.tint(color = it) }
            )

        }
    } else {
        Image(
            painter = painter,
            contentDescription = "Icono",
            modifier = Modifier.size(size = designTokens.components.iconItemSize),
            colorFilter = tint?.let { ColorFilter.tint(color = it) }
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
                designTokens = designTokens
            )
        }
    }

}

@Composable
fun <T> SharedList(
    items: List<T>,
    key: (item: T) -> Any = { it.hashCode() },
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
    footer: (LazyListScope.() -> Unit)? = null,
    itemContent: @Composable (item: T) -> Unit
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
        verticalArrangement = Arrangement.spacedBy(space = 16.dp)
    ) {
        items(
            items = items,
            key = key
        ) { item ->
            itemContent(item)
        }

        footer?.invoke(this)
    }
}

@Composable
fun SharedTabRow(
    selectedTabIndex: Int,
    designTokens: DesignTokens,
    tabs: @Composable () -> Unit,

    ) {
    TabRow(
        selectedTabIndex = selectedTabIndex,
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
            )
            .border(
                width = 1.dp,
                color = Color.Gray.copy(alpha = 0.4f),
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
            )
            .padding(all = 6.dp),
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
    designTokens: DesignTokens,
) {

    Tab(
        modifier = Modifier
            .height(height = 35.dp)
            .background(
                color = if (selected) splashBackground else Color.White,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
            ),
        selected = selected,
        onClick = onClick,
        text = {
            Text(
                text = text,
                fontSize = designTokens.typography.bodyFontSize,
                fontFamily = FontFamily.SansSerif,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
        },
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
    contentHeader: (@Composable () -> Unit)? = null,
    designTokens: DesignTokens,
    limitContentWidth: Boolean = false,
    showFloating: Boolean = false,
    onAdd: () -> Unit = {},
    showScrollToTopButton: Boolean = false,
    listSize: Int = 0,
    actions: (@Composable RowScope.() -> Unit)? = null,
    bottomBar: (@Composable () -> Unit) = {},
    listState: LazyListState = rememberLazyListState()
) {


    val scope = rememberCoroutineScope()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                modifier = Modifier.fillMaxWidth(),
                actions = {
                    actions?.invoke(this)
                },
                title = {
                    Text(
                        text = title,
                        fontSize = designTokens.components.topAppBarTitleSize,
                        fontWeight = FontWeight.Medium,
                        fontFamily = FontFamily.SansSerif,
                        color = Color.Black,
                    )
                },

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
        bottomBar = bottomBar,
        floatingActionButton = {

            Column(
                horizontalAlignment = Alignment.End
            ) {
                val showButton by remember {
                    derivedStateOf {
                        listState.firstVisibleItemIndex > 0
                    }
                }

                if (showScrollToTopButton) {
                    AnimatedVisibility(
                        visible = showButton && listSize > 5,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        FloatingActionButton(
                            onClick = {
                                scope.launch {
                                    listState.animateScrollToItem(index = 0)
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.ArrowUpward,
                                contentDescription = "Subir"
                            )
                        }
                    }
                }
            }

            if (showFloating) {
                SharedExtendedFab(
                    text = "Registrar Gasto",
                    onAdd = onAdd,
                    designTokens = designTokens,
                )
            }
        },
        containerColor = appBackgroundColor
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues = paddingValues),
            state = listState,
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            contentPadding = PaddingValues(all = designTokens.spacing.screenPadding)
        ) {
            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Column {
                        contentHeader?.invoke()
                    }
                }
            }
            content()
        }

    }
}


@Composable
fun SectionButton(
    buttonText: String = "Guardar",
    onCancel: () -> Unit = {},
    onConfirm: () -> Unit = {},
    isLoading: Boolean = false,
    isTwoButton: Boolean = true,
    designTokens: DesignTokens
) {

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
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
            buttonText = buttonText,
            onClicked = onConfirm,
            isLoading = isLoading,
            designTokens = designTokens
        )
    }
}
