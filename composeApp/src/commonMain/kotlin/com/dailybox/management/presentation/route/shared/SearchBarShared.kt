package com.dailybox.management.presentation.route.shared

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign

import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dailybox.management.data.relations.ProductWithUnits
import com.dailybox.management.presentation.theme.DesignTokens

@Composable
fun SharedSearchBar(
    placeholder: String,
    query: String,
    onQueryChange: (String) -> Unit,
    isSearchStock: Boolean = false,
    designTokens: DesignTokens,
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
    designTokens: DesignTokens,
    isFilterRealTime: Boolean = false,
    customizableSearchBar: (@Composable () -> Unit)? = null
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
        if (isFilterRealTime) {
            customizableSearchBar?.invoke()
        } else {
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
}

@Composable
fun DropdownSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    searchResults: List<ProductWithUnits>,
    onResultClick: (String) -> Unit,
    onClearClick: () -> Unit,
    designTokens: DesignTokens,
    warningError: String?,
    isLoading: Boolean,
    isReadOnly: Boolean
) {
    var isDropdownVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester = remember { FocusRequester() })
            .onFocusChanged { focusState ->
                // Muestra la lista si el campo está enfocado y hay texto
                isDropdownVisible = focusState.isFocused && query.isNotEmpty()
            }
    ) {
        Column {
            OutlinedTextField(
                enabled = !isLoading,
                value = query,
                onValueChange = {
                    if (!isReadOnly) {
                        onQueryChange(it)
                        isDropdownVisible = it.isNotEmpty()
                    }
                },
                placeholder = { Text(text = "Buscar producto...") },
                modifier = Modifier.fillMaxWidth()
                    .background(
                        color = Color.White,
                        shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
                    ),
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search Icon")
                },
                trailingIcon = {
                    if (!isReadOnly) {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = {
                                onClearClick()
                                isDropdownVisible = false
                                focusManager.clearFocus()
                            }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    }
                },
                isError = warningError != null,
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
                singleLine = true,
                maxLines = 1,
                minLines = 1,
                readOnly = isReadOnly,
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
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBoxExpanded)
            )


            if (!isReadOnly) {

                if (isDropdownVisible && searchResults.isNotEmpty()) {
                    SharedCardDesign(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 5.dp),
                        designTokens = designTokens
                    ) {
                        LazyColumn(
                            modifier = Modifier.heightIn(max = 250.dp)
                        ) {
                            itemsIndexed(items = searchResults) { index, result ->
                                val name = "${result.product.name} ${result.product.measure}"
                                ListItem(
                                    headlineContent = { Text(name) },
                                    modifier = Modifier.clickable {
                                        if (!isReadOnly) {
                                            onResultClick(name)
                                            isDropdownVisible = false
                                            focusManager.clearFocus()
                                        }
                                    }
                                )
                                if (index < searchResults.size) {
                                    HorizontalDivider(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(height = 1.dp),
                                        thickness = DividerDefaults.Thickness,
                                        color = Color(0xFFE5E7EB)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}