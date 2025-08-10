package com.dailybox.management.ui.route.shared

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.BottomAppBar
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.R
import com.dailybox.management.ui.route.model.BottomNavItem
import com.dailybox.management.ui.route.model.MainTab
import com.dailybox.management.ui.route.model.MainTab.*
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.bottomNavBackground
import com.dailybox.management.ui.theme.fabBackground
import com.dailybox.management.ui.theme.fabTextColor
import com.dailybox.management.ui.theme.navItemActiveColor
import com.dailybox.management.ui.theme.navItemInactiveColor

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
fun MainFabForTab(selectedTab: MainTab, onAdd: () -> Unit) {
    when (selectedTab) {
        PRODUCTS -> SharedExtendedFab(text = "Agregar productos", onAdd = onAdd)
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
    selectedTab: MainTab
) {

    var expanded by remember { mutableStateOf(value = false) }
    TopAppBar(
        scrollBehavior = scrollBehavior,
        actions = {

            when (selectedTab) {
                DASHBOARD, PRODUCTS -> {
                    IconButton(onClick = { expanded = !expanded }) {
                        Icon(imageVector = Icons.Filled.Menu, contentDescription = "Buscar")
                    }
                }

                REPORTS -> {
                    IconButton(onClick = {}) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_download),
                            contentDescription = "Descargar",
                            colorFilter = ColorFilter.tint(color = fabBackground)
                        )
                    }
                }

                DEBT -> {
                    Text(
                        text = "Total:5",
                        modifier = Modifier.padding(end = 10.dp),
                        fontSize = 18.sp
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
                GetOptionByScreen(selectedTab = selectedTab) {
                    expanded = false
                }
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
            titleContentColor = MaterialTheme.colorScheme.onSurface
        ),
        modifier = Modifier.graphicsLayer {
            shadowElevation = 16f
        }
    )

}

@Composable
fun GetOptionByScreen(selectedTab: MainTab, onDismissRequest: () -> Unit) {
    return when (selectedTab) {
        DASHBOARD -> DashboardOption(onDismissRequest)
        PRODUCTS -> ProductsOption(onDismissRequest)
        SALES -> {}
        REPORTS -> {}
        DEBT -> {}
        PROFILE -> {}
    }
}

@Composable
fun ProductsOption(onDismissRequest: () -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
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
            leadingIcon = painterResource(id = R.drawable.ic_sort_az)
        )
        DropItemShared(
            text = "Nombre (Z-A)",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_sort_za)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Precio (Menor a Mayor",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_dollar)
        )
        DropItemShared(
            text = "Precio (Mayor a menor",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_dollar)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Cantidad (Menor a Mayor",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_sort_19)
        )
        DropItemShared(
            text = "Cantidad (Mayor a Menor)",
            onItemClick = {
                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_sort_91)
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
            leadingIcon = painterResource(id = R.drawable.ic_top_seller)
        )
        DropItemShared(
            text = "Descargar Reporte",
            onItemClick = {

                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_download)
        )
        HorizontalDivider(Modifier, DividerDefaults.Thickness, DividerDefaults.color)
        DropItemShared(
            text = "Personalizar",
            onItemClick = {

                onDismissRequest()
            },
            leadingIcon = painterResource(id = R.drawable.ic_config)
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
            iconResId = R.drawable.ic_dashboard,
            labelResId = R.string.tab_dashboard,
            contentDescriptionResId = R.string.tab_dashboard
        ),
        BottomNavItem(
            tab = PRODUCTS,
            iconResId = R.drawable.ic_products,
            labelResId = R.string.tab_products,
            contentDescriptionResId = R.string.tab_products
        ),
        BottomNavItem(
            tab = SALES,
            iconResId = R.drawable.ic_sales,
            labelResId = R.string.tab_sales,
            contentDescriptionResId = R.string.tab_sales
        ),
        BottomNavItem(
            tab = REPORTS,
            iconResId = R.drawable.ic_reports,
            labelResId = R.string.tab_reports,
            contentDescriptionResId = R.string.tab_reports
        ),
        BottomNavItem(
            tab = DEBT,
            iconResId = R.drawable.ic_debt,
            labelResId = R.string.tab_debt,
            contentDescriptionResId = R.string.tab_debt
        ),
        BottomNavItem(
            tab = PROFILE,
            iconResId = R.drawable.ic_profile,
            labelResId = R.string.tab_profile,
            contentDescriptionResId = R.string.tab_profile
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
                        painter = painterResource(id = item.iconResId),
                        contentDescription = stringResource(
                            id = item.contentDescriptionResId ?: item.labelResId
                        ),
                        tint = if (isSelected) navItemActiveColor else navItemInactiveColor,
                        size = 24.dp
                    )
                },

                label = {
                    Text(
                        text = stringResource(id = item.labelResId),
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
    scrollBehavior: TopAppBarScrollBehavior
) {
    when (selectedTab) {
        MainTab.DASHBOARD -> TopAppBarShared(
            nameTopBar = "Dashboard",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior
        )

        MainTab.PRODUCTS -> TopAppBarShared(
            nameTopBar = "Productos",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
        )

        MainTab.SALES -> TopAppBarShared(
            nameTopBar = "Ventas",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
        )

        MainTab.REPORTS -> TopAppBarShared(
            nameTopBar = "Reportes",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
        )

        MainTab.DEBT -> TopAppBarShared(
            nameTopBar = "Morosos",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
        )

        MainTab.PROFILE -> TopAppBarShared(
            nameTopBar = "Perfil",
            selectedTab = selectedTab,
            showNavigationIcon = showNavigationIcon,
            onNavigationClick = onNavigationClick,
            scrollBehavior = scrollBehavior,
        )
    }
}
