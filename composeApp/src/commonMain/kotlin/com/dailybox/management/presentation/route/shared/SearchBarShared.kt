package com.dailybox.management.presentation.route.shared

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
fun SharedSearchBar(
    placeholder: String,
    query: String,
    onQueryChange: (String) -> Unit,
    isSearchStock: Boolean = false,
    designTokens: DesignTokens
) {

    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()

    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier
            .fillMaxWidth()
            .height(height = 56.dp)
            .background(
                color = Color.White,
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
            ),
        placeholder = {
            Text(
                text = placeholder,
                color = if (isSearchStock) Color.Black else Color.Gray,
                overflow = TextOverflow.Ellipsis,
                fontSize = designTokens.typography.bodyFontSize,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
        },
        leadingIcon = if (!isSearchStock) {
            {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Buscar",
                    modifier = Modifier.size(size = designTokens.components.bottomBarIconSize)
                )
            }
        } else null,
        trailingIcon = {
            AnimatedVisibility(
                visible = !isSearchStock && query.isNotBlank()
            ) {
                IconButton(
                    onClick = { onQueryChange("") }
                ) {
                    Icon(
                        imageVector = Icons.Default.Clear,
                        contentDescription = "Limpiar búsqueda",
                        tint = Color.Gray,
                        modifier = Modifier.size(size = designTokens.components.iconItemSize)
                    )
                }
            }


            AnimatedVisibility(visible = isSearchStock) {
                Icon(
                    imageVector = if (isFocused) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (isFocused) "Contraer" else "Expandir",
                    tint = Color.Gray,
                    modifier = Modifier.size(size = designTokens.components.iconItemSize)

                )
            }

        },
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color.White,
            disabledContainerColor = Color.White,
            focusedBorderColor = Color.Gray,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.4f),
            focusedTextColor = Color.Black,
            unfocusedTextColor = Color.Black,
            cursorColor = Color.Black,
            focusedPlaceholderColor = Color.Gray,
            unfocusedPlaceholderColor = Color.Gray
        ),
        shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded),
        singleLine = true,
        interactionSource = interactionSource,
        keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Text,
            imeAction = ImeAction.Search
        )
    )
}

@Composable
fun SearchCustomShared(
    title: String? = null,
    placeholder: String = "Buscar producto...",
    designTokens: DesignTokens
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        if (title != null) {
            Text(
                text = title,
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif
            )
        }
        SharedSearchBar(
            query = "",
            placeholder = placeholder,
            isSearchStock = true,
            designTokens = designTokens,
            onQueryChange = {

            }
        )

    }
}
