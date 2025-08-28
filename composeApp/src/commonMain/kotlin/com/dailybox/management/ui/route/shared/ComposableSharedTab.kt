package com.dailybox.management.ui.route.shared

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
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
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
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.times
import com.dailybox.management.ui.route.model.AppScreen
import com.dailybox.management.ui.route.model.BottomNavItem
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.model.MainTab.*
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.ProductUIState
import com.dailybox.management.ui.route.screentab.inventoryScreen.model.TabField
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.borderCard
import com.dailybox.management.ui.theme.bottomNavBackground
import com.dailybox.management.ui.theme.containerColorCard
import com.dailybox.management.ui.theme.fabBackground
import com.dailybox.management.ui.theme.fabTextColor
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.navItemActiveColor
import com.dailybox.management.ui.theme.navItemInactiveColor
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_config
import dailybox.composeapp.generated.resources.ic_dashboard
import dailybox.composeapp.generated.resources.ic_debt
import dailybox.composeapp.generated.resources.ic_dollar
import dailybox.composeapp.generated.resources.ic_download
import dailybox.composeapp.generated.resources.ic_inventory
import dailybox.composeapp.generated.resources.ic_profile
import dailybox.composeapp.generated.resources.ic_reports
import dailybox.composeapp.generated.resources.ic_sales
import dailybox.composeapp.generated.resources.ic_sort_19
import dailybox.composeapp.generated.resources.ic_sort_91
import dailybox.composeapp.generated.resources.ic_sort_az
import dailybox.composeapp.generated.resources.ic_sort_za
import dailybox.composeapp.generated.resources.ic_stock_log
import dailybox.composeapp.generated.resources.ic_top_seller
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
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(if (isPressed) 0.96f else 1f, label = "fabScale")

    ExtendedFloatingActionButton(
        onClick = onAdd,
        icon = {
            Icon(
                imageVector = icon,
                contentDescription = text,
                modifier = Modifier.size(24.dp)
            )
        },
        text = {
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold)
            )
        },
        containerColor = fabBackground,
        contentColor = fabTextColor,
        shape = RoundedCornerShape(50),
        elevation = FloatingActionButtonDefaults.elevation(
            defaultElevation = 14.dp,
            pressedElevation = 20.dp,
            focusedElevation = 16.dp,
            hoveredElevation = 16.dp
        ),
        modifier = Modifier
            .scale(scale)
            .padding(horizontal = 12.dp, vertical = 8.dp)
            .graphicsLayer {
                shadowElevation = 24f
                shape = RoundedCornerShape(50)
                clip = true
            },
        interactionSource = interactionSource
    )
}

@Composable
fun MainFabForTab(selectedTab: MainTab, onAdd: () -> Unit, productUIState: ProductUIState) {
    val productNameTab =
        if (productUIState.tab == TabField.PRODUCT) "Agregar productos" else "Agregar stock"
    when (selectedTab) {
        INVENTORY -> SharedExtendedFab(text = productNameTab, onAdd = onAdd)
        SALES -> SharedExtendedFab(text = "Agregar ventas", onAdd = onAdd)
        DEBT -> SharedExtendedFab(text = "Agregar moroso", onAdd = onAdd)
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
    navigationTo: (String) -> Unit
) {

    var expanded by remember { mutableStateOf(value = false) }
    val scrolledElevation = 16.dp
    TopAppBar(
        scrollBehavior = scrollBehavior,
        actions = {

            when (selectedTab) {
                DASHBOARD, INVENTORY -> {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(imageVector = Icons.Filled.Menu, contentDescription = "Buscar")
                    }
                }

                REPORTS -> {
                    IconButton(onClick = {}) {
                        Image(
                            painter = painterResource(Res.drawable.ic_download),
                            contentDescription = "Descargar",
                            colorFilter = ColorFilter.tint(color = fabBackground)
                        )
                    }
                }

                DEBT -> {
                    InfoDefaulter(
                        title = "Activos: ",
                        value = "4",
                    )
                }

                else -> {}

            }
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },

                offset = DpOffset(x = (-8).dp, y = 0.dp), // Pequeño ajuste a la izquierda
                shape = RoundedCornerShape(12.dp), // Esquinas más redondeadas
                containerColor = appBackgroundColor, // Color de fondo elevado
                tonalElevation = 6.dp, // Una sutil elevación tonal
                shadowElevation = 12.dp, // Una sombra más notoria para un efecto flotante
                border = BorderStroke(
                    width = 1.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )

            ) {
                GetOptionByScreen(
                    selectedTab = selectedTab,
                    onDismissRequest = {
                        expanded = false
                    },
                    navigationTo = navigationTo
                )
            }


        },
        title = {
            Text(
                text = nameTopBar,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontWeight = FontWeight.Bold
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
                // Elevación dinámica y moderna basada en el scroll
                shadowElevation =
                    (scrolledElevation + (scrollBehavior.state.overlappedFraction * 12.dp)).toPx()

                // Transparencia dinámica para efecto glassmorphism premium
                alpha = 0.98f + (scrollBehavior.state.overlappedFraction * 0.02f)

                // Rotación sutil y elegante
                rotationZ = scrollBehavior.state.overlappedFraction * 0.3f

                // Escala sutil para feedback visual premium
                scaleX = 1f + (scrollBehavior.state.overlappedFraction * 0.015f)
                scaleY = 1f + (scrollBehavior.state.overlappedFraction * 0.015f)

                // Transformación de perspectiva para efecto 3D sutil
                translationX = scrollBehavior.state.overlappedFraction * 2f
                translationY = scrollBehavior.state.overlappedFraction * 1f
            }

    )

}

@Composable
fun InfoDefaulter(
    title: String,
    value: String,
) {
    Box(modifier = Modifier.padding(end = 10.dp)) {
        Row(
            modifier = Modifier
                .background(
                    color = Color(color = 0XFFe0f1ed),
                    shape = RoundedCornerShape(size = 10.dp)

                ).padding(all = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = 6.dp)
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.ic_debt),
                contentDescription = "Warning",
                colorFilter = ColorFilter.tint(color = loginButtonBackground),
                modifier = Modifier.size(size = 22.dp)
            )
            Text(text = title, fontSize = 16.sp, color = loginButtonBackground)
            Text(
                text = value,
                fontSize = 16.sp,
                color = loginButtonBackground,
                fontWeight = FontWeight.Bold
            )

        }
    }

}


@Composable
fun GetOptionByScreen(
    selectedTab: MainTab,
    onDismissRequest: () -> Unit,
    navigationTo: (String) -> Unit
) {
    return when (selectedTab) {
        DASHBOARD -> DashboardOption(onDismissRequest)
        INVENTORY -> InventoryOption(onDismissRequest, navigationTo)
        SALES -> {}
        REPORTS -> {}
        DEBT -> {}
        PROFILE -> {}
    }
}

@Composable
fun InventoryOption(onDismissRequest: () -> Unit, navigationTo: (String) -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = 5.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = "Ordenar por:",
            fontSize = 15.sp,
            color = Color.Gray,
            modifier = Modifier.padding(start = 10.dp)
        )
        DropItemShared(
            text = "Nombre (A-Z)",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_sort_az)
        )
        DropItemShared(
            text = "Nombre (Z-A)",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_sort_za)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Precio (Menor a Mayor",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_dollar)
        )
        DropItemShared(
            text = "Precio (Mayor a menor",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_dollar)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Cantidad (Menor a Mayor",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_sort_19)
        )
        DropItemShared(
            text = "Cantidad (Mayor a Menor)",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_sort_91)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Movimientos de inventario",
            onItemClick = {
                navigationTo(AppScreen.InventoryMovementScreen.route)
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_stock_log)
        )
    }
}

@Composable
fun DropItemShared(
    text: String,
    onItemClick: () -> Unit,
    leadingIcon: Painter
) {
    DropdownMenuItem(
        text = { Text(text = text, fontSize = 16.sp) },
        onClick = onItemClick,
        leadingIcon = {
            Image(
                painter = leadingIcon,
                contentDescription = text,
                modifier = Modifier.size(size = 26.dp)
            )
        }
    )
}

@Composable
fun DashboardOption(
    onDismissRequest: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = 8.dp)
    ) {
        DropItemShared(
            text = "Productos más vendidos",
            onItemClick = {

                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_top_seller)
        )
        DropItemShared(
            text = "Descargar Reporte",
            onItemClick = {

                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_download)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Personalizar",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(Res.drawable.ic_config)
        )
    }
}


@Composable
fun IconTabNavigation(
    painter: Painter,
    contentDescription: String,
    tint: Color = Color.Unspecified,
    size: Dp = 24.dp
) {
    Image(
        painter = painter,
        contentDescription = contentDescription,
        modifier = Modifier.size(size),
        colorFilter = if (tint != Color.Unspecified) ColorFilter.tint(tint) else null
    )
}

@Composable
fun MainBottomNavigation(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit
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
        tonalElevation = 12.dp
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
                        size = 24.dp
                    )
                },

                label = {
                    Text(
                        text = item.label,
                        fontSize = 12.sp,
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
    navigationTo: (String) -> Unit
) {
    when (selectedTab) {
        DASHBOARD -> TopAppBarShared(
            nameTopBar = "Dashboard",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
            navigationTo = navigationTo
        )

        INVENTORY -> TopAppBarShared(
            nameTopBar = "Inventario",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
            navigationTo = navigationTo
        )

        SALES -> TopAppBarShared(
            nameTopBar = "Ventas",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
            navigationTo = navigationTo
        )

        REPORTS -> TopAppBarShared(
            nameTopBar = "Reportes",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
            navigationTo = navigationTo
        )

        DEBT -> TopAppBarShared(
            nameTopBar = "Morosos",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
            navigationTo = navigationTo
        )

        PROFILE -> TopAppBarShared(
            nameTopBar = "Perfil",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
            navigationTo = navigationTo
        )
    }
}

@Composable
fun SharedCardDesign(
    modifier: Modifier,
    borderStroke: Color = borderCard,
    containerColor: Color = containerColorCard,
    content: @Composable (ColumnScope) -> Unit
) {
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
            defaultElevation = 2.dp
        ),
        content = content
    )

}


@Composable
fun InfoCard(
    data: InfoCardData,
    size: Dp = 25.dp,
    onDoubleTap: (Offset) -> Unit
) {
    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth()
            .pointerInput(key1 = Unit) {
                detectTapGestures(onDoubleTap = onDoubleTap)
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = data.title,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp,
                        color = Color(0xFF333333)
                    )
                    Box(
                        modifier = Modifier
                            .background(
                                color = data.backgroundBox,
                                shape = RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = data.badgeText,
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row {
                    Text(
                        text = data.label,
                        color = Color(0xFF666666),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal
                    )
                    Text(
                        text = data.value,
                        color = data.iconTint,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                data.extraValue?.let {
                    Row {
                        Text(
                            text = "Cliente: ",
                            color = Color(0xFF666666),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Normal
                        )
                        Text(
                            text = it,
                            color = Color.Black,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                }
            }

            Image(
                painter = painterResource(resource = data.iconRes),
                contentDescription = "Card Icon",
                modifier = Modifier.size(size = size),
                colorFilter = ColorFilter.tint(color = data.iconTint)
            )
        }
    }
}



