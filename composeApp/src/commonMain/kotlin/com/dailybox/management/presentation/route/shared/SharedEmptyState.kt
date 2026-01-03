package com.dailybox.management.presentation.route.shared

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.dailybox.management.presentation.theme.DesignTokens
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.ic_inbox_empty
import org.jetbrains.compose.resources.painterResource

@Composable
fun SharedEmptyState(
    title: String,
    designTokens: DesignTokens
) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.dialogPadding),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(resource = Res.drawable.ic_inbox_empty),
                contentDescription = "Vacio",
                modifier = Modifier.size(size = designTokens.components.iconCardSize),
                colorFilter = ColorFilter.tint(color = Color.Gray)
            )
            Spacer(modifier = Modifier.height(height = designTokens.spacing.dialogItemPaddingVertical))
            Text(
                text = title,
                fontSize = designTokens.typography.headerTitleFontSize,
                color = Color.Gray,
                fontWeight = FontWeight.Medium,
                fontFamily = FontFamily.SansSerif
            )
        }
    }
}
