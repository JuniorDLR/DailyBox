package com.dailybox.management.presentation.route.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.loginButtonBackground

@Composable
fun ChipDesign(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    leadingIcon: Painter? = null,
    designTokens: DesignTokens
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                fontFamily = FontFamily.SansSerif,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            )
        },
        shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded),
        colors = FilterChipDefaults.filterChipColors(
            containerColor = Color.White,
            selectedContainerColor = loginButtonBackground,
            labelColor = Color.Black,
            selectedLabelColor = Color.White
        ),
        border = BorderStroke(
            width = 1.dp, color = Color.Transparent
        ),
        elevation = FilterChipDefaults.filterChipElevation(
            elevation = 2.dp, pressedElevation = 2.dp
        ),
        leadingIcon = if (leadingIcon != null) {
            {
                Image(
                    painter = leadingIcon,
                    contentDescription = "Filter",
                    colorFilter = ColorFilter.tint(color = if (selected) Color.White else Color.Black),
                    modifier = Modifier.size(size = designTokens.components.iconItemSize)
                )
            }
        } else null
    )
}
