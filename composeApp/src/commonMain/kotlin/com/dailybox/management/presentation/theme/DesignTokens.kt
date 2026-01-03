package com.dailybox.management.presentation.theme

import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun getAppDesignTokens(windowSizeClass: WindowSizeClass): DesignTokens {
    return when (windowSizeClass.widthSizeClass) {
        WindowWidthSizeClass.Compact -> AppDesign.Compact
        WindowWidthSizeClass.Medium -> AppDesign.Medium
        WindowWidthSizeClass.Expanded -> AppDesign.Expanded
        else -> AppDesign.Compact
    }
}

object AppDesign {
    val Compact = DesignTokens(
        spacing = SpacingTokens(
            screenPadding = 16.dp,
            verticalItemSpacing = 15.dp,
            horizontalItemSpacing = 15.dp,
            dialogPadding = 24.dp,
            dialogSpacing = 16.dp,
            dialogItemSpacing = 8.dp,
            dialogItemPaddingHorizontal = 16.dp,
            dialogItemPaddingVertical = 12.dp,
            cardPadding = 16.dp,
            verticalCardContentSpacing = 8.dp,
            horizontalSpacing = 8.dp,
            contentSpacing = 10.dp
        ),
        typography = TypographyTokens(
            dashboardValueFontSize = 28.sp,
            bodyFontSize = 16.sp,
            headerTitleFontSize = 18.sp,
            primaryContentFontSize = 28.sp,
            supportingContentFontSize = 14.sp,
            bottomBarLabelSize = 12.sp,
            textButtonFabFontSize = 16.sp,
            textSmall = 14.sp,
        ),
        components = ComponentTokens(
            dashboardCardHeight = 180.dp,
            generalRoundedCornerShape = 16.dp,
            shapeRoundedBox = 8.dp,
            shapeRoundedBoxExpanded = 12.dp,
            expandedIconSize = 24.dp,
            dialogMaxHeight = 250.dp,
            dashboardIconSize = 24.dp,
            warningIconSize = 48.dp,
            mainIconSize = 64.dp,
            separatorWidth = 2.dp,
            separatorHeight = 100.dp,
            topAppBarTitleSize = 25.sp,
            bottomBarIconSize = 24.dp,
            fabIconSize = 14.dp,
            iconCardSize = 30.dp,
            sizeBox = 45.dp,
            iconItemSize = 20.dp
        ),
        isWide = false
    )

    val Medium = DesignTokens(
        spacing = SpacingTokens(
            screenPadding = 24.dp,
            verticalItemSpacing = 16.dp,
            horizontalItemSpacing = 19.dp,
            dialogPadding = 32.dp,
            dialogSpacing = 24.dp,
            dialogItemSpacing = 12.dp,
            dialogItemPaddingHorizontal = 20.dp,
            dialogItemPaddingVertical = 16.dp,
            cardPadding = 20.dp,
            verticalCardContentSpacing = 12.dp,
            horizontalSpacing = 12.dp,
            contentSpacing = 12.dp
        ),
        typography = TypographyTokens(
            dashboardValueFontSize = 32.sp,
            bodyFontSize = 18.sp,
            headerTitleFontSize = 20.sp,
            primaryContentFontSize = 32.sp,
            supportingContentFontSize = 16.sp,
            bottomBarLabelSize = 14.sp,
            textButtonFabFontSize = 20.sp,
            textSmall = 12.sp,
        ),
        components = ComponentTokens(
            dashboardCardHeight = 220.dp,
            generalRoundedCornerShape = 20.dp,
            shapeRoundedBox = 11.dp,
            expandedIconSize = 27.dp,
            dialogMaxHeight = 350.dp,
            dashboardIconSize = 32.dp,
            warningIconSize = 60.dp,
            mainIconSize = 80.dp,
            separatorWidth = 3.dp,
            separatorHeight = 120.dp,
            topAppBarTitleSize = 25.sp,
            bottomBarIconSize = 26.dp,
            fabIconSize = 25.dp,
            iconCardSize = 30.dp,
            shapeRoundedBoxExpanded = 15.dp,
            sizeBox = 48.dp,
            iconItemSize = 24.dp
        ),
        isWide = true
    )

    val Expanded = DesignTokens(
        spacing = SpacingTokens(
            screenPadding = 32.dp,
            verticalItemSpacing = 20.dp,
            horizontalItemSpacing = 23.dp,
            dialogPadding = 40.dp,
            dialogSpacing = 32.dp,
            dialogItemSpacing = 16.dp,
            dialogItemPaddingHorizontal = 24.dp,
            dialogItemPaddingVertical = 20.dp,
            cardPadding = 24.dp,
            verticalCardContentSpacing = 16.dp,
            horizontalSpacing = 16.dp,
            contentSpacing = 16.dp
        ),
        typography = TypographyTokens(
            dashboardValueFontSize = 36.sp,
            bodyFontSize = 20.sp,
            headerTitleFontSize = 22.sp,
            primaryContentFontSize = 36.sp,
            supportingContentFontSize = 18.sp,
            bottomBarLabelSize = 16.sp,
            textButtonFabFontSize = 22.sp,
            textSmall = 14.sp,
        ),
        components = ComponentTokens(
            dashboardCardHeight = 250.dp,
            generalRoundedCornerShape = 24.dp,
            shapeRoundedBox = 14.dp,
            dialogMaxHeight = 450.dp,
            dashboardIconSize = 36.dp,
            warningIconSize = 72.dp,
            mainIconSize = 96.dp,
            separatorWidth = 4.dp,
            separatorHeight = 150.dp,
            topAppBarTitleSize = 24.sp,
            bottomBarIconSize = 28.dp,
            fabIconSize = 30.dp,
            iconCardSize = 33.dp,
            expandedIconSize = 30.dp,
            shapeRoundedBoxExpanded = 18.dp,
            sizeBox = 51.dp,
            iconItemSize = 28.dp
        ),
        isWide = true
    )
}

data class SpacingTokens(
    val screenPadding: Dp,
    val verticalItemSpacing: Dp,
    val horizontalItemSpacing: Dp,
    val cardPadding: Dp,
    val verticalCardContentSpacing: Dp,
    val horizontalSpacing: Dp,
    val contentSpacing: Dp,
    val dialogPadding: Dp,
    val dialogSpacing: Dp,
    val dialogItemSpacing: Dp,
    val dialogItemPaddingHorizontal: Dp,
    val dialogItemPaddingVertical: Dp
)

data class TypographyTokens(
    val dashboardValueFontSize: TextUnit,
    val bodyFontSize: TextUnit,
    val headerTitleFontSize: TextUnit,
    val primaryContentFontSize: TextUnit,
    val supportingContentFontSize: TextUnit,
    val bottomBarLabelSize: TextUnit,
    val textButtonFabFontSize: TextUnit,
    val textSmall: TextUnit
)

data class ComponentTokens(
    val dashboardCardHeight: Dp,
    val generalRoundedCornerShape: Dp,
    val shapeRoundedBox: Dp,
    val shapeRoundedBoxExpanded: Dp,
    val sizeBox: Dp,
    val expandedIconSize: Dp,
    val dialogMaxHeight: Dp,
    val dashboardIconSize: Dp,
    val warningIconSize: Dp,
    val mainIconSize: Dp,
    val separatorWidth: Dp,
    val separatorHeight: Dp,
    val topAppBarTitleSize: TextUnit,
    val bottomBarIconSize: Dp,
    val fabIconSize: Dp,
    val iconCardSize: Dp,
    val iconItemSize: Dp,
)

data class DesignTokens(
    val spacing: SpacingTokens,
    val typography: TypographyTokens,
    val components: ComponentTokens,
    val isWide: Boolean
)