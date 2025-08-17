package com.dailybox.management.ui.route.screentab.dashboardScreen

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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.Dp
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Brush
import com.dailybox.management.ui.theme.inputIconErrorColor
import com.dailybox.management.ui.theme.loginButtonTextColor

@Composable
fun CardDesign(
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    backgroundBrush: Brush? = null,
    cornerRadius: Dp = 16.dp,
    height: Dp? = null,
    header: @Composable RowScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(color = containerColor, shape = RoundedCornerShape(size = cornerRadius))
            .then(
                if (height != null) {
                    Modifier.height(height = height)
                } else {
                    Modifier
                }
            )
            .then(
                if (backgroundBrush != null) {
                    Modifier.background(
                        brush = backgroundBrush,
                        shape = RoundedCornerShape(size = cornerRadius)
                    )
                } else {
                    Modifier
                }
            ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 8.dp),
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
    titleColor: Color = loginButtonTextColor,
    iconTint: Color = loginButtonTextColor.copy(alpha = 0.85f)
) {
    Row {
        Text(
            text = title,
            fontSize = 18.sp,
            color = titleColor,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.alignByBaseline()
        )
        Spacer(Modifier.weight(1f))
        Icon(
            painter = icon,
            contentDescription = title,
            tint = iconTint,
            modifier = Modifier.size(48.dp).alignByBaseline()
        )
    }
}

@Composable
fun HeaderLeadingIcon(
    title: String,
    icon: Painter,
    tint: Color,
) {
    Icon(
        painter = icon,
        contentDescription = title,
        tint = tint,
        modifier = Modifier.size(size = 30.dp)
    )
    Spacer(Modifier.padding(horizontal = 8.dp))
    Text(
        text = title,
        fontSize = 18.sp,
        color = tint,
        fontWeight = FontWeight.Medium
    )
}

@Composable
fun ContentPrimaryAndSupporting(
    primary: String,
    supporting: String,
    primaryColor: Color,
    secondaryColor: Color,
    isDashboard: Boolean = false
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 10.dp),
        horizontalAlignment = if (isDashboard) Alignment.Start else Alignment.CenterHorizontally
    ) {
        Text(text = primary, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = primaryColor)
        Text(
            text = supporting,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = secondaryColor
        )
    }
}

@Composable
fun VerticalSeparator(color: Color) {
    Box(
        modifier = Modifier
            .width(width = 2.dp)
            .height(height = 100.dp)
            .background(color)
    )
}

@Composable
fun TopDebt(
    name: String,
    amount: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = name,
            color = Color.Gray
        )
        Text(
            text = amount,
            color = inputIconErrorColor,
            fontWeight = FontWeight.SemiBold
        )

    }


}