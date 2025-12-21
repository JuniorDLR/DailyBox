package com.dailybox.management.presentation.route.screentab.dashboardScreen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.inputIconErrorColor
import com.dailybox.management.presentation.theme.loginButtonTextColor

@Composable
fun CardDesign(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    backgroundBrush: Brush? = null,
    designTokens: DesignTokens,
    height: Dp? = null,
    header: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val otherHeight = if (height != null) {
        Modifier.height(height = height)
    } else {
        Modifier
    }

    val otherBackground = if (backgroundBrush != null) {
        Modifier.background(
            brush = backgroundBrush,
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
        )
    } else {
        Modifier
    }
    Box(
        modifier = modifier.fillMaxWidth().background(
            color = containerColor,
            shape = RoundedCornerShape(size = designTokens.components.generalRoundedCornerShape)
        )
            .then(other = otherHeight)
            .then(other = otherBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.cardPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.Start
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                content = header
            )
            content()
        }
    }
}

@Composable
fun HeaderTrailingIcon(
    title: String,
    icon: Painter,
    designTokens: DesignTokens,
    isDailyCard: Boolean = false,
    titleColor: Color = loginButtonTextColor,
    iconTint: Color = loginButtonTextColor.copy(alpha = 0.85f)
) {

    val size = if (isDailyCard) 42.dp else designTokens.components.dashboardIconSize

    Row {
        Text(
            text = title,
            fontSize = designTokens.typography.headerTitleFontSize,
            color = titleColor,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.alignByBaseline()
        )
        Spacer(Modifier.weight(1f))
        Icon(
            painter = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(size = size).alignByBaseline()
        )
    }
}

@Composable
fun HeaderLeadingIcon(
    title: String,
    icon: Painter,
    designTokens: DesignTokens,
    tint: Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = icon,
            contentDescription = title,
            tint = tint,
            modifier = Modifier.size(designTokens.components.dashboardIconSize)
        )
        Spacer(Modifier.width(width = designTokens.spacing.horizontalSpacing))
        Text(
            text = title,
            color = tint,
            fontSize = designTokens.typography.headerTitleFontSize,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            fontFamily = FontFamily.SansSerif,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}


@Composable
fun ContentPrimaryAndSupporting(
    primary: String,
    supporting: String,
    designTokens: DesignTokens,
    primaryColor: Color,
    secondaryColor: Color,
    isDashboard: Boolean = false
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (!isDashboard) 10.dp else 0.dp),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = if (isDashboard) Alignment.Start else Alignment.CenterHorizontally
    ) {
        Text(
            text = primary,
            fontSize = designTokens.typography.primaryContentFontSize,
            fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.SansSerif,
            color = primaryColor,
            textAlign = TextAlign.Center
        )
        Text(
            text = supporting,
            fontSize = designTokens.typography.supportingContentFontSize,
            color = secondaryColor,
            textAlign = TextAlign.Center,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal
        )
    }
}

@Composable
fun VerticalSeparator(color: Color, designTokens: DesignTokens) {
    Box(
        modifier = Modifier
            .width(width = designTokens.components.separatorWidth)
            .height(height = designTokens.components.separatorHeight)
            .background(color = color)
    )
}

@Composable
fun TopDebt(
    name: String, amount: String, designTokens: DesignTokens
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name,
            color = Color.Gray,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.Normal,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(end = 4.dp)
        )
        Text(
            text = amount,
            color = inputIconErrorColor,
            fontWeight = FontWeight.SemiBold,
            fontSize = designTokens.typography.bodyFontSize,
            fontFamily = FontFamily.SansSerif,
            maxLines = 1
        )
    }
}