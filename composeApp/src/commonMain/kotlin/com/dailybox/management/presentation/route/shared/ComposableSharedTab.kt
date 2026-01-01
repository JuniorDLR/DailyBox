package com.dailybox.management.presentation.route.shared

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.dailybox.management.presentation.route.mainScreen.DashBoardOption
import com.dailybox.management.presentation.route.mainScreen.InventoryOption
import com.dailybox.management.presentation.route.model.BottomNavItem
import com.dailybox.management.presentation.route.model.MainTab
import com.dailybox.management.presentation.route.model.MainTab.*
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.presentation.route.mainScreen.MainViewModel
import com.dailybox.management.presentation.route.mainScreen.ScreenAction
import com.dailybox.management.presentation.route.model.AppScreen
import com.dailybox.management.presentation.route.screentab.debtScreen.viewmodel.DebtViewModel
import com.dailybox.management.presentation.route.screentab.inventoryScreen.model.InventoryUIState
import com.dailybox.management.presentation.route.screentab.salesScreen.formatCordobas
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.borderCard
import com.dailybox.management.presentation.theme.bottomNavBackground
import com.dailybox.management.presentation.theme.containerColorCard
import com.dailybox.management.presentation.theme.fabBackground
import com.dailybox.management.presentation.theme.fabTextColor
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.navItemActiveColor
import com.dailybox.management.presentation.theme.navItemInactiveColor
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_dashboard
import dailybox.composeapp.generated.resources.ic_debt
import dailybox.composeapp.generated.resources.ic_download
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_profile
import dailybox.composeapp.generated.resources.ic_receipt
import dailybox.composeapp.generated.resources.ic_reports
import dailybox.composeapp.generated.resources.ic_sales
import dailybox.composeapp.generated.resources.tab_dashboard
import dailybox.composeapp.generated.resources.tab_debt
import dailybox.composeapp.generated.resources.tab_inventory
import dailybox.composeapp.generated.resources.tab_profile
import dailybox.composeapp.generated.resources.tab_reports
import dailybox.composeapp.generated.resources.tab_sales
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource


@Composable
fun SharedExtendedFab(
    text: String,
    onAdd: () -> Unit,
    icon: ImageVector = Icons.Default.Add,
    designTokens: DesignTokens,
    isRail: Boolean = false,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "fabScale")


    val fabModifier = Modifier
        .scale(scale)
        .padding(
            horizontal = designTokens.spacing.verticalItemSpacing,
            vertical = designTokens.spacing.verticalItemSpacing
        )
        .graphicsLayer {
            shadowElevation = designTokens.spacing.dialogPadding.toPx()
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
            clip = true
        }

    if (isRail) {
        FloatingActionButton(
            onClick = onAdd,
            containerColor = fabBackground,
            contentColor = fabTextColor,
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = designTokens.spacing.verticalItemSpacing,
                pressedElevation = designTokens.spacing.cardPadding
            ),
            modifier = fabModifier,
            interactionSource = interactionSource
        ) {
            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier.size(designTokens.components.bottomBarIconSize)
            )
        }
    } else {
        ExtendedFloatingActionButton(
            onClick = onAdd,
            icon = {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(designTokens.components.dashboardIconSize)
                )
            },
            text = {
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    fontSize = designTokens.typography.textButtonFabFontSize
                )
            },
            containerColor = fabBackground,
            contentColor = fabTextColor,
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape),
            elevation = FloatingActionButtonDefaults.elevation(
                defaultElevation = designTokens.spacing.verticalItemSpacing,
                pressedElevation = designTokens.spacing.cardPadding
            ),
            modifier = fabModifier,
            interactionSource = interactionSource
        )
    }
}

@Composable
fun MainFabForTab(
    selectedTab: MainTab,
    onAdd: () -> Unit,
    inventoryUIState: InventoryUIState,
    designTokens: DesignTokens,
    isRail: Boolean = false
) {
    val productNameTab =
        if (inventoryUIState.tab == TabField.PRODUCT) "Agregar productos" else "Agregar stock"
    when (selectedTab) {
        INVENTORY -> SharedExtendedFab(
            text = productNameTab,
            onAdd = onAdd,
            designTokens = designTokens,
            isRail = isRail
        )

        SALES -> SharedExtendedFab(
            text = "Agregar ventas",
            onAdd = onAdd,
            designTokens = designTokens,
            isRail = isRail
        )

        DEBT -> SharedExtendedFab(
            text = "Agregar moroso",
            onAdd = onAdd,
            designTokens = designTokens,
            isRail = isRail
        )


        else -> {}
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarShared(
    nameTopBar: String,
    showNavigationIcon: Boolean = false,
    onNavigationClick: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior,
    selectedTab: MainTab,
    navigationTo: (String) -> Unit,
    mainViewModel: MainViewModel,
    designTokens: DesignTokens,
    debtViewModel: DebtViewModel,
) {

    var expanded by remember { mutableStateOf(value = false) }
    val scrolledElevation = designTokens.spacing.cardPadding


    val debtCounts by debtViewModel.debtCounts.collectAsState()
    TopAppBar(
        scrollBehavior = scrollBehavior,
        actions = {
            when (selectedTab) {
                DASHBOARD, INVENTORY -> {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(
                            imageVector = Icons.Filled.Menu,
                            contentDescription = "Buscar",
                            modifier = Modifier.size(size = 30.dp)
                        )
                    }
                }

                REPORTS -> {
                    IconButton(onClick = {}) {
                        Image(
                            painter = painterResource(resource = Res.drawable.ic_download),
                            contentDescription = "Descargar",
                            colorFilter = ColorFilter.tint(color = fabBackground)
                        )
                    }
                }

                DEBT -> {
                    InfoDefaulter(
                        value1 = debtCounts.active.toString(),
                        value2 = debtCounts.withoutDebt.toString(),
                        value3 = debtCounts.total.toString(),
                        designTokens = designTokens,
                    )
                }


                SALES -> {
                    IconButton(onClick = {
                        mainViewModel.navigateTo(route = AppScreen.ReceiptScreen.route)
                    }) {
                        Image(
                            painter = painterResource(resource = Res.drawable.ic_receipt),
                            contentDescription = "Gastos",
                            modifier = Modifier.size(size = 30.dp)
                        )
                    }
                }

                else -> {}
            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                offset = DpOffset(x = (-8).dp, y = 0.dp),
                shape = RoundedCornerShape(size = designTokens.spacing.verticalItemSpacing),
                containerColor = appBackgroundColor,
                tonalElevation = 6.dp,
                shadowElevation = 4.dp,
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
            ) {
                GetOptionByScreen(
                    selectedTab = selectedTab,
                    onItemClick = { option ->
                        mainViewModel.showDialogShared(option = option)
                        expanded = false
                    },
                    navigationTo = navigationTo,
                    designTokens = designTokens
                )
            }
        },
        title = {
            Text(
                text = nameTopBar,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = designTokens.components.topAppBarTitleSize
                ),
                color = MaterialTheme.colorScheme.onSurface
            )
        },
        navigationIcon = {
            if (showNavigationIcon && onNavigationClick != null) {
                IconButton(onClick = onNavigationClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = Color.Black
                    )
                }

            } else null
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = bottomNavBackground,
            scrolledContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier
            .graphicsLayer {
                val overlapFraction = scrollBehavior.state.overlappedFraction
                shadowElevation =
                    (scrolledElevation + (overlapFraction * designTokens.spacing.verticalItemSpacing)).toPx()
                alpha = 0.98f + (overlapFraction * 0.02f)
                rotationZ = overlapFraction * 0.3f
                scaleX = 1f + (overlapFraction * 0.015f)
                scaleY = 1f + (overlapFraction * 0.015f)
                translationX = overlapFraction * 2f
                translationY = overlapFraction * 1f
            }
    )
}

@Composable
fun InfoDefaulter(
    value1: String,
    value2: String? = null,
    value3: String? = null,
    designTokens: DesignTokens,
    isRail: Boolean = false

) {
    Box(
        modifier = Modifier.padding(end = if (isRail) 0.dp else designTokens.spacing.verticalItemSpacing)
    ) {
        if (isRail) {
            Box(
                modifier = Modifier
                    .background(
                        color = Color(color = 0XFFe0f1ed),
                        shape = RoundedCornerShape(size = designTokens.spacing.horizontalSpacing)
                    )
                    .padding(all = designTokens.spacing.verticalCardContentSpacing),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = value1,
                    fontSize = designTokens.typography.bodyFontSize,
                    color = loginButtonBackground,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.SansSerif
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .padding(
                        horizontal = designTokens.spacing.horizontalSpacing,
                        vertical = designTokens.spacing.verticalCardContentSpacing
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Text(
                    text = buildAnnotatedString {
                        val labelColor = Color.Gray
                        val positiveColor = Color.Red
                        val mainColor = Color.Black

                        withStyle(style = SpanStyle(color = labelColor)) { append("Con deudas: ") }
                        withStyle(
                            style = SpanStyle(
                                color = positiveColor,
                                fontWeight = FontWeight.Bold
                            )
                        ) { append(value1) }

                        append("  |  ")

                        withStyle(style = SpanStyle(color = labelColor)) { append("Sin deudas: ") }
                        withStyle(
                            style = SpanStyle(
                                color = mainColor,
                                fontWeight = FontWeight.Bold
                            )
                        ) { append("$value2") }

                        value3?.let {
                            append("  |  ")
                            withStyle(style = SpanStyle(color = labelColor)) { append("Total: ") }
                            withStyle(
                                style = SpanStyle(
                                    color = mainColor,
                                    fontWeight = FontWeight.Bold
                                )
                            ) { append(it) }
                        }
                    },
                    fontSize = designTokens.typography.textSmall,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }


        }
    }
}

@Composable
fun GetOptionByScreen(
    selectedTab: MainTab,
    onItemClick: (ScreenAction) -> Unit,
    navigationTo: (String) -> Unit,
    designTokens: DesignTokens
) {
    return when (selectedTab) {
        DASHBOARD -> DashboardOptionDesign(onItemClick = onItemClick, designTokens = designTokens)
        INVENTORY -> InventoryOptionDesign(
            onItemClick = onItemClick,
            navigationTo = navigationTo,
            designTokens = designTokens
        )

        else -> {}
    }
}

@Composable
fun InventoryOptionDesign(
    onItemClick: (ScreenAction) -> Unit,
    navigationTo: (String) -> Unit,
    designTokens: DesignTokens
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Ordenar por:",
            fontSize = designTokens.typography.bodyFontSize,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.SemiBold,
            color = Color.Gray,
            modifier = Modifier.padding(start = designTokens.spacing.verticalCardContentSpacing)
        )
        DropItemShared(
            action = InventoryOption.NameAZ,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        DropItemShared(
            action = InventoryOption.NameZA,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        HorizontalDivider(
            modifier = Modifier,
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )
        DropItemShared(
            action = InventoryOption.PriceLowToHigh,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        DropItemShared(
            action = InventoryOption.PriceHighToLow,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        HorizontalDivider(
            modifier = Modifier,
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )
        DropItemShared(
            action = InventoryOption.AmountLowToHigh,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        DropItemShared(
            action = InventoryOption.AmountHighToLow,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        HorizontalDivider(
            modifier = Modifier,
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )
        DropItemShared(
            action = InventoryOption.InventoryMovement,
            onItemClick = { action ->
                onItemClick(action)
                navigationTo(AppScreen.InventoryMovementScreen.route)
            },
            designTokens = designTokens
        )
    }
}

@Composable
fun DropItemShared(
    action: ScreenAction,
    onItemClick: (ScreenAction) -> Unit,
    designTokens: DesignTokens
) {
    DropdownMenuItem(
        text = {
            Text(
                text = action.text,
                fontWeight = FontWeight.SemiBold,
                fontSize = designTokens.typography.bodyFontSize,
                fontFamily = FontFamily.SansSerif,
            )
        },
        onClick = { onItemClick(action) },
        leadingIcon = {
            Image(
                painter = action.icon,
                contentDescription = action.text,
                modifier = Modifier.size(size = designTokens.components.dashboardIconSize)
            )
        }
    )
}

@Composable
fun DashboardOptionDesign(
    onItemClick: (ScreenAction) -> Unit,
    designTokens: DesignTokens
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalCardContentSpacing)
    ) {
        DropItemShared(
            action = DashBoardOption.TopSellingProducts,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        DropItemShared(
            action = DashBoardOption.DownloadReports,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
        HorizontalDivider(
            modifier = Modifier,
            thickness = DividerDefaults.Thickness,
            color = DividerDefaults.color
        )
        DropItemShared(
            action = DashBoardOption.CustomLayout,
            onItemClick = onItemClick,
            designTokens = designTokens
        )
    }
}

@Composable
fun IconTabNavigation(
    painter: Painter,
    contentDescription: String,
    tint: Color = Color.Unspecified,
    size: Dp,
) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        colorFilter = if (tint != Color.Unspecified) ColorFilter.tint(color = tint) else null
    )
}

@Composable
fun MainBottomNavigation(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    designTokens: DesignTokens
) {
    val navItems = listOf(
        BottomNavItem(
            tab = DASHBOARD,
            icon = painterResource(Res.drawable.ic_dashboard),
            label = stringResource(Res.string.tab_dashboard),
            contentDescription = stringResource(Res.string.tab_dashboard)
        ),
        BottomNavItem(
            tab = SALES,
            icon = painterResource(Res.drawable.ic_sales),
            label = stringResource(Res.string.tab_sales),
            contentDescription = stringResource(Res.string.tab_sales)
        ),
        BottomNavItem(
            tab = INVENTORY,
            icon = painterResource(Res.drawable.ic_inventory),
            label = stringResource(Res.string.tab_inventory),
            contentDescription = stringResource(Res.string.tab_inventory)
        ),
        BottomNavItem(
            tab = DEBT,
            icon = painterResource(Res.drawable.ic_debt),
            label = stringResource(Res.string.tab_debt),
            contentDescription = stringResource(Res.string.tab_debt)
        ),
        BottomNavItem(
            tab = REPORTS,
            icon = painterResource(Res.drawable.ic_reports),
            label = stringResource(Res.string.tab_reports),
            contentDescription = stringResource(Res.string.tab_reports)
        ),
        BottomNavItem(
            tab = PROFILE,
            icon = painterResource(Res.drawable.ic_profile),
            label = stringResource(Res.string.tab_profile),
            contentDescription = stringResource(Res.string.tab_profile)
        )
    )

    val navBarItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = navItemActiveColor,
        selectedTextColor = navItemActiveColor,
        unselectedIconColor = navItemInactiveColor,
        unselectedTextColor = Color.Black,
        indicatorColor = Color.White
    )

    BottomAppBar(
        containerColor = bottomNavBackground,
        contentColor = Color.Black,
        tonalElevation = designTokens.spacing.verticalItemSpacing
    ) {
        navItems.forEach { item ->
            val isSelected = selectedTab == item.tab
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.tab) },
                icon = {
                    IconTabNavigation(
                        painter = item.icon,
                        contentDescription = item.contentDescription ?: item.label,
                        tint = if (isSelected) navItemActiveColor else navItemInactiveColor,
                        size = designTokens.components.bottomBarIconSize
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = designTokens.typography.bottomBarLabelSize,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                },
                alwaysShowLabel = isSelected,
                colors = navBarItemColors
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainTopBar(
    selectedTab: MainTab,
    showNavigationIcon: Boolean = false,
    onNavigationClick: (() -> Unit)? = null,
    scrollBehavior: TopAppBarScrollBehavior,
    navigationTo: (String) -> Unit,
    mainViewModel: MainViewModel,
    windowSizeClass: WindowSizeClass,
    debtViewModel: DebtViewModel
) {
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val title = when (selectedTab) {
        DASHBOARD -> "Dashboard"
        INVENTORY -> "Inventario"
        SALES -> "Ventas"
        REPORTS -> "Reportes"
        DEBT -> "Morosos"
        PROFILE -> "Perfil"
    }

    TopAppBarShared(
        nameTopBar = title,
        showNavigationIcon = showNavigationIcon,
        onNavigationClick = onNavigationClick,
        scrollBehavior = scrollBehavior,
        selectedTab = selectedTab,
        navigationTo = navigationTo,
        mainViewModel = mainViewModel,
        debtViewModel = debtViewModel,
        designTokens = designTokens
    )
}

@Composable
fun SharedCardDesign(
    modifier: Modifier,
    designTokens: DesignTokens,
    borderStroke: Color = borderCard,
    containerColor: Color = containerColorCard,
    isSearchBar: Boolean = false,
    content: @Composable (ColumnScope) -> Unit,
) {

    val shape =
        if (!isSearchBar) RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape) else CardDefaults.shape
    Card(
        modifier = modifier,
        border = BorderStroke(
            width = 1.dp,
            color = borderStroke
        ),
        colors = CardDefaults.cardColors(
            containerColor = containerColor
        ),
        elevation = CardDefaults.elevatedCardElevation(
            defaultElevation = 4.dp
        ),
        shape = shape,
        content = content
    )
}

@Composable
fun InfoCard(
    data: InfoCardData,
    designTokens: DesignTokens,
    onDoubleTap: (Offset) -> Unit,
    onTap: (Offset) -> Unit = {},
    onLongPress: ((Offset) -> Unit)? = null
) {
    val isContainerOnly = !data.isActiveDebts && data.containerDebts > 0
    val blueColor = Color(0xFF1976D2) // Blue like the "Total" card or similar
    val blueBackground = Color(0xFFE3F2FD)

    val backgroundBox = when {
        data.selectedCard == SelectedCard.DEBT && isContainerOnly -> blueBackground
        data.selectedCard == SelectedCard.DEBT -> Color(0XFFfff2f3)
        data.selectedCard == SelectedCard.SALE -> loginButtonBackground
        else -> Color.White
    }

    val headerInfoColor = when {
        data.selectedCard == SelectedCard.DEBT && isContainerOnly -> blueColor
        data.selectedCard == SelectedCard.DEBT -> Color.Red
        data.selectedCard == SelectedCard.SALE -> backgroundBox
        else -> Color.Black
    }

    val iconTint = when {
        data.selectedCard == SelectedCard.DEBT && isContainerOnly -> blueColor
        data.selectedCard == SelectedCard.DEBT -> Color(0XFFe90613)
        data.selectedCard == SelectedCard.SALE -> navItemInactiveColor
        else -> Color.Gray
    }

    val borderStroke = when {
        data.isActiveDebts -> Color(0XFFe90613).copy(alpha = 0.3f)
        isContainerOnly -> blueColor.copy(alpha = 0.3f)
        else -> borderCard
    }

    SharedCardDesign(
        borderStroke = borderStroke,
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(key1 = Unit) {
                detectTapGestures(
                    onTap = onTap,
                    onDoubleTap = onDoubleTap,
                    onLongPress = onLongPress
                )
            },
        designTokens = designTokens
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.cardPadding),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(weight = 1f),
                verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
            ) {
                HeaderInfoCard(
                    designTokens = designTokens,
                    data = data,
                    backgroundBox = headerInfoColor,
                    isContainerOnly = isContainerOnly,
                    themeColor = blueColor
                )

                when (data.selectedCard) {
                    SelectedCard.DEBT -> DebtCardDesign(
                        isActiveDebts = data.isActiveDebts,
                        isContainerOnly = isContainerOnly,
                        themeColor = blueColor,
                        designTokens = designTokens,
                        data = data,
                    )

                    SelectedCard.SALE -> SalesCardDesign(
                        designTokens = designTokens,
                        data = data,
                    )
                }
            }

            data.iconRes?.let {

                Box(
                    modifier = Modifier
                        .background(
                            color = if (data.selectedCard == SelectedCard.SALE) Color.Transparent else backgroundBox,
                            shape = RoundedCornerShape(size = designTokens.components.sizeBox)
                        )
                        .padding(all = designTokens.spacing.contentSpacing)
                ) {
                    Image(
                        painter = painterResource(resource = it),
                        contentDescription = "Card Icon",
                        modifier = Modifier.size(size = designTokens.components.iconCardSize),
                        colorFilter = ColorFilter.tint(color = iconTint)
                    )

                }
            }
        }
    }
}

@Composable
fun HeaderInfoCard(
    designTokens: DesignTokens,
    data: InfoCardData,
    backgroundBox: Color,
    isContainerOnly: Boolean = false,
    themeColor: Color = Color(0xFF1976D2)
) {


    Row(
        horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = data.title,
            fontWeight = FontWeight.Bold,
            fontSize = designTokens.typography.bodyFontSize,
            fontFamily = FontFamily.SansSerif,
            color = Color(color = 0xFF333333)
        )
        
        // Monetary debt badge
        data.badgeText?.let { badgeText ->

            val text = if (data.selectedCard == SelectedCard.SALE) badgeText else if (isContainerOnly) "$badgeText Envases" else "$badgeText Activas"
            val color = when {
                badgeText == "Crédito" -> Color.Red
                data.selectedCard == SelectedCard.SALE -> loginButtonBackground
                data.isActiveDebts -> Color.Red
                isContainerOnly -> themeColor
                else -> backgroundBox
            }
            Box(
                modifier = Modifier
                    .background(
                        color = color,
                        shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                    )
                    .padding(horizontal = designTokens.spacing.contentSpacing)
            ) {
                Text(
                    text = text,
                    color = Color.White,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }

        if (data.selectedCard == SelectedCard.DEBT && data.containerDebts > 0 && !isContainerOnly) {
            Row(
                modifier = Modifier
                    .background(
                        color = Color(0xFF0891b2),
                        shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox)
                    )
                    .padding(horizontal = designTokens.spacing.contentSpacing),
                horizontalArrangement = Arrangement.spacedBy(space = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.LocalDrink,
                    contentDescription = "Envases",
                    tint = Color.White,
                    modifier = Modifier.size(size = 14.dp)
                )
                Text(
                    text = "${data.containerDebts}",
                    color = Color.White,
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
fun SalesCardDesign(
    designTokens: DesignTokens,
    data: InfoCardData
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.Start
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
        ) {
            Text(
                text = data.label,
                color = Color.Black,
                fontSize = designTokens.typography.supportingContentFontSize,
                fontWeight = FontWeight.SemiBold,
                fontFamily = FontFamily.SansSerif
            )
            Text(
                text = data.value.toString(),
                color = Color.Gray,
                fontSize = designTokens.typography.supportingContentFontSize,
                fontWeight = FontWeight.Normal,
                fontFamily = FontFamily.SansSerif
            )
        }
        data.extraValue?.let {
            Row(
                horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
            ) {
                Text(
                    text = "Cliente:",
                    color = Color.Black,
                    fontSize = designTokens.typography.supportingContentFontSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif
                )
                Text(
                    text = it,
                    color = Color.Gray,
                    fontSize = designTokens.typography.supportingContentFontSize,
                    fontWeight = FontWeight.Normal,
                    fontFamily = FontFamily.SansSerif
                )
            }
        }
    }
}

@Composable
fun DebtCardDesign(
    data: InfoCardData,
    designTokens: DesignTokens,
    isActiveDebts: Boolean,
    isContainerOnly: Boolean = false,
    themeColor: Color = Color(0xFF1976D2)
) {
    val colorText = when {
        isActiveDebts -> Color.Red
        isContainerOnly -> themeColor
        else -> Color.Gray
    }
    val fontWeight = if (isActiveDebts || isContainerOnly) FontWeight.Bold else FontWeight.Medium

    val displayText = if (isContainerOnly) {
        data.value ?: "0" // Display raw value (count) without currency formatting
    } else {
        data.value?.toDoubleOrNull()?.let {
            formatCordobas(it)
        } ?: data.value ?: "$0.00"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing)
    ) {
        Text(
            text = displayText,
            color = colorText,
            fontSize = designTokens.typography.headerTitleFontSize,
            fontWeight = fontWeight,
            fontFamily = FontFamily.SansSerif
        )
        Text(
            text = data.label,
            color = colorText,
            fontSize = designTokens.typography.supportingContentFontSize,
            fontWeight = FontWeight.SemiBold,
            fontFamily = FontFamily.SansSerif
        )
    }

}
