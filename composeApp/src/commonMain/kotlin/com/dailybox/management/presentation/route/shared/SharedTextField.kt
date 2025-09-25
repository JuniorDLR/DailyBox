package com.dailybox.management.presentation.route.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.presentation.theme.backgroundField
import com.dailybox.management.presentation.theme.borderField
import com.dailybox.management.presentation.theme.splashBackground


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomOutlinedTextField(
    textFieldData: TextFieldData
) {
    val (
        modifier,
        value,
        text,
        placeholder,
        onValueChange,
        keyboardType,
        isLoading,
        warningError,
        painter,
        designTokens
    ) = textFieldData

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = 5.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            text = text,
            fontSize = designTokens.typography.bodyFontSize,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Normal
        )
        OutlinedTextField(
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            maxLines = 1,
            minLines = 1,
            isError = warningError != null,
            value = value,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType ?: KeyboardType.Text
            ),
            placeholder = { Text(text = placeholder, color = Color.Gray.copy(alpha = 0.8f)) },
            onValueChange = { newValue ->
                onValueChange(newValue)
            },
            shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox),
            supportingText = {
                if (warningError != null) {
                    Text(
                        text = warningError,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth(),
                        fontSize = designTokens.typography.supportingContentFontSize,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Normal,
                        textAlign = TextAlign.Start
                    )
                }
            },
            trailingIcon = if (painter != null) {
                {
                    SharedImage(
                        background = Color.Transparent,
                        painter = painter,
                        tint = Color.Black.copy(alpha = 0.3f),
                        isOnlyImage = true,
                        designTokens = designTokens
                    )
                }
            } else null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = Color.White,
                unfocusedContainerColor = backgroundField,
                errorBorderColor = MaterialTheme.colorScheme.error,
                unfocusedTextColor = Color.Gray,
                focusedTextColor = Color.Black,
                unfocusedBorderColor = borderField,
                focusedBorderColor = splashBackground
            )
        )


    }
}
