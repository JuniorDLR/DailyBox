package com.dailybox.management.ui.route.shared

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.BottomAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.R
import com.dailybox.management.ui.route.model.BottomNavItem
import com.dailybox.management.ui.route.model.MainTab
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
        MainTab.PRODUCTS -> SharedExtendedFab(text = "Agregar productos", onAdd = onAdd)
        MainTab.SALES -> SharedExtendedFab(text = "Agregar ventas", onAdd = onAdd)
        MainTab.DEBT -> SharedExtendedFab(text = "Agregar moroso", onAdd = onAdd)
        else -> {}
    }

}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TopAppBarShared(
    nameTopBar: String,
    showNavigationIcon: Boolean = false,
    onNavigationClick: (() -> Unit)? = null
) {
    TopAppBar(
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
            shadowElevation = 8f
        }
    )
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
            tab = MainTab.DASHBOARD,
            iconResId = R.drawable.ic_dashboard,
            labelResId = R.string.tab_dashboard,
            contentDescriptionResId = R.string.tab_dashboard
        ),
        BottomNavItem(
            tab = MainTab.PRODUCTS,
            iconResId = R.drawable.ic_products,
            labelResId = R.string.tab_products,
            contentDescriptionResId = R.string.tab_products
        ),
        BottomNavItem(
            tab = MainTab.SALES,
            iconResId = R.drawable.ic_sales,
            labelResId = R.string.tab_sales,
            contentDescriptionResId = R.string.tab_sales
        ),
        BottomNavItem(
            tab = MainTab.REPORTS,
            iconResId = R.drawable.ic_reports,
            labelResId = R.string.tab_reports,
            contentDescriptionResId = R.string.tab_reports
        ),
        BottomNavItem(
            tab = MainTab.DEBT,
            iconResId = R.drawable.ic_debt,
            labelResId = R.string.tab_debt,
            contentDescriptionResId = R.string.tab_debt
        ),
        BottomNavItem(
            tab = MainTab.PROFILE,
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
        containerColor =bottomNavBackground,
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

@Composable
fun MainTopBar(
    selectedTab: MainTab,
    showNavigationIcon: Boolean = false,
    onNavigationClick: (() -> Unit)? = null
) {
    when (selectedTab) {
        MainTab.DASHBOARD -> TopAppBarShared(
            nameTopBar = "Dashboard",
            onNavigationClick = onNavigationClick
        )

        MainTab.PRODUCTS -> TopAppBarShared(
            nameTopBar = "Productos",
            onNavigationClick = onNavigationClick
        )

        MainTab.SALES -> TopAppBarShared(
            nameTopBar = "Ventas",
            onNavigationClick = onNavigationClick
        )

        MainTab.REPORTS -> TopAppBarShared(
            nameTopBar = "Reportes",
            onNavigationClick = onNavigationClick
        )

        MainTab.DEBT -> TopAppBarShared(
            nameTopBar = "Morosos",
            onNavigationClick = onNavigationClick
        )

        MainTab.PROFILE -> TopAppBarShared(
            nameTopBar = "Perfil",
            onNavigationClick = onNavigationClick
        )
    }
}
