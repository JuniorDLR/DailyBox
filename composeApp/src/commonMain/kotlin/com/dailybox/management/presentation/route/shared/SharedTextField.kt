package com.dailybox.management.presentation.route.shared

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.route.screentab.inventoryScreen.sharedComponents.SharedImage
import com.dailybox.management.presentation.theme.DesignTokens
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
        designTokens,
        isPassword,
        readOnly,
        isDescription,
        isDone,
        imeAction,
        onClick,
        isFilterMovement
    ) = textFieldData

    var passwordVisible by remember { mutableStateOf(false) }
    val visualTransformation =
        if (!passwordVisible) VisualTransformation.None else PasswordVisualTransformation(mask = '*')

    val focusRequester = remember {
        FocusRequester()
    }

    val focusManager = LocalFocusManager.current
    val unfocusedBorderColor = when {
        !readOnly -> borderField
        isFilterMovement && !readOnly -> borderField
        else -> Color.Transparent
    }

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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isFilterMovement) {
                        Modifier.pointerInput(Unit) {
                            detectTapGestures(onTap = {
                                onClick()
                            })
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            OutlinedTextField(
                enabled = !isLoading && !isFilterMovement,
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester),
                singleLine = !isDescription,
                minLines = 1,
                readOnly = readOnly || isFilterMovement,
                isError = warningError != null,
                value = value,
                visualTransformation = visualTransformation,
                placeholder = { Text(text = placeholder, color = Color.Gray.copy(alpha = 0.8f)) },
                shape = RoundedCornerShape(size = designTokens.components.shapeRoundedBox),
                keyboardOptions = KeyboardOptions(
                    imeAction = imeAction,
                    keyboardType = keyboardType ?: KeyboardType.Text
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        if (isDone) {
                            focusManager.clearFocus()
                            onClick()
                        }
                    },
                    onNext = {
                        if (!isDone) {
                            focusManager.moveFocus(FocusDirection.Down)
                        }
                    }
                ),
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
                trailingIcon = {
                    TypeOfTrailingIcon(
                        painter = painter,
                        designTokens = designTokens,
                        passwordVisible = passwordVisible,
                        isPassword = isPassword,
                        onClick = { passwordVisible = !passwordVisible }
                    )
                },
                onValueChange = { newValue ->
                    onValueChange(newValue)
                },
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = backgroundField,
                    errorBorderColor = MaterialTheme.colorScheme.error,
                    unfocusedTextColor = Color.Gray,
                    focusedTextColor = Color.Black,
                    unfocusedBorderColor = unfocusedBorderColor,
                    focusedBorderColor = if (!readOnly) splashBackground else Color.Transparent
                )
            )
        }

        if (isDescription) {
            Text(
                text = "Describa la razón por la cual se realiza este ajuste de inventario",
                fontSize = designTokens.typography.textSmall,
                color = Color.Gray,
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Medium,
            )
        }


    }
}

@Composable
fun TypeOfTrailingIcon(
    painter: Painter?,
    designTokens: DesignTokens,
    passwordVisible: Boolean,
    onClick: () -> Unit,
    isPassword: Boolean
) {
    if (isPassword) {
        val image = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility
        val description = if (passwordVisible) "Mostrar contraseña" else "Ocultar contraseña"

        IconButton(onClick = onClick) {
            Icon(imageVector = image, contentDescription = description)
        }
    } else {
        painter?.let {
            SharedImage(
                background = Color.Transparent,
                painter = it,
                tint = Color.Black.copy(alpha = 0.3f),
                isOnlyImage = true,
                designTokens = designTokens
            )
        }
    }
}

