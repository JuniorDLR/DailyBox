package com.dailybox.management.ui.theme

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun getAppDesignTokens(widthSizeClass: WindowWidthSizeClass): DesignTokens {
    return when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> AppDesign.Compact
        WindowWidthSizeClass.Medium -> AppDesign.Medium
        WindowWidthSizeClass.Expanded -> AppDesign.Expanded
        else -> AppDesign.Compact
    }
}

object AppDesign {
    val Compact = DesignTokens(
        screenPadding = 16.dp,
        cardSpacing = 12.dp,
        titleFontSize = 28.sp,
        bodyFontSize = 16.sp,
        cardHeight = 180.dp,
        roundedCornerShape = 16.dp,
        dialogPadding = 24.dp,
        dialogSpacing = 16.dp,
        dialogMaxHeight = 250.dp,
        dialogItemSpacing = 8.dp,
        dialogItemPaddingHorizontal = 16.dp,
        dialogItemPaddingVertical = 12.dp,
        cardPadding = 16.dp,
        cardContentSpacing = 8.dp,
        headerTitleFontSize = 18.sp,
        headerIconSize = 28.dp,
        warningIconSize = 48.dp,
        mainIconSize = 64.dp,
        horizontalSpacing = 8.dp,
        primaryContentFontSize = 28.sp,
        supportingContentFontSize = 14.sp,
        contentSpacing = 10.dp,
        separatorWidth = 2.dp,
        separatorHeight = 100.dp
    )

    val Medium = DesignTokens(
        screenPadding = 24.dp,
        cardSpacing = 16.dp,
        titleFontSize = 32.sp,
        bodyFontSize = 18.sp,
        cardHeight = 220.dp,
        roundedCornerShape = 20.dp,
        dialogPadding = 32.dp,
        dialogSpacing = 24.dp,
        dialogMaxHeight = 350.dp,
        dialogItemSpacing = 12.dp,
        dialogItemPaddingHorizontal = 20.dp,
        dialogItemPaddingVertical = 16.dp,
        cardPadding = 20.dp,
        cardContentSpacing = 12.dp,
        headerTitleFontSize = 20.sp,
        headerIconSize = 32.dp,
        warningIconSize = 60.dp,
        mainIconSize = 80.dp,
        horizontalSpacing = 12.dp,
        primaryContentFontSize = 32.sp,
        supportingContentFontSize = 16.sp,
        contentSpacing = 12.dp,
        separatorWidth = 3.dp,
        separatorHeight = 120.dp
    )

    val Expanded = DesignTokens(
        screenPadding = 32.dp,
        cardSpacing = 20.dp,
        titleFontSize = 36.sp,
        bodyFontSize = 20.sp,
        cardHeight = 250.dp,
        roundedCornerShape = 24.dp,
        dialogPadding = 40.dp,
        dialogSpacing = 32.dp,
        dialogMaxHeight = 450.dp,
        dialogItemSpacing = 16.dp,
        dialogItemPaddingHorizontal = 24.dp,
        dialogItemPaddingVertical = 20.dp,
        cardPadding = 24.dp,
        cardContentSpacing = 16.dp,
        headerTitleFontSize = 22.sp,
        headerIconSize = 36.dp,
        warningIconSize = 72.dp,
        mainIconSize = 96.dp,
        horizontalSpacing = 16.dp,
        primaryContentFontSize = 36.sp,
        supportingContentFontSize = 18.sp,
        contentSpacing = 16.dp,
        separatorWidth = 4.dp,
        separatorHeight = 150.dp
    )
}

data class DesignTokens(
    val screenPadding: Dp,
    val cardSpacing: Dp,
    val titleFontSize: TextUnit,
    val bodyFontSize: TextUnit,
    val cardHeight: Dp,
    val roundedCornerShape: Dp,
    val dialogPadding: Dp,
    val dialogSpacing: Dp,
    val dialogMaxHeight: Dp,
    val dialogItemSpacing: Dp,
    val dialogItemPaddingHorizontal: Dp,
    val dialogItemPaddingVertical: Dp,
    val cardPadding: Dp,
    val cardContentSpacing: Dp,
    val headerTitleFontSize: TextUnit,
    val headerIconSize: Dp,
    val warningIconSize: Dp,
    val mainIconSize: Dp,
    val horizontalSpacing: Dp,
    val primaryContentFontSize: TextUnit,
    val supportingContentFontSize: TextUnit,
    val contentSpacing: Dp,
    val separatorWidth: Dp,
    val separatorHeight: Dp
)