package com.dailybox.management.presentation.authentication.shared

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.authIconBackground
import com.dailybox.management.presentation.theme.authTitleColor
import com.dailybox.management.presentation.theme.loginButtonBackground
import com.dailybox.management.presentation.theme.loginButtonTextColor
import com.dailybox.management.presentation.theme.splashBackground
import dailybox.composeapp.generated.resources.Res
import dailybox.composeapp.generated.resources.splash
import org.jetbrains.compose.resources.painterResource

@Composable
fun InputShared(
    inputDataShared: InputDataShared
) {

    val (value,
        placeholder,
        warningError,
        isPassword,
        icon,
        isLoading,
        onValueChange) = inputDataShared

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text(text = placeholder, color = Color.Gray.copy(alpha = 0.8f)) },
        leadingIcon = {
            Icon(
                imageVector = icon,
                contentDescription = placeholder,
                tint = Color.Gray
            )
        },
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        singleLine = true,
        maxLines = 1,
        minLines = 1,
        isError = warningError != null,
        supportingText = {
            if (warningError != null) {
                Text(
                    text = warningError,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start
                )
            }
        },
        enabled = !isLoading,
        keyboardOptions = inputDataShared.keyboardOptions,
        keyboardActions = inputDataShared.keyboardActions,
        colors = OutlinedTextFieldDefaults.colors(
            errorBorderColor = MaterialTheme.colorScheme.error,
            unfocusedTextColor = Color.Gray,
            focusedTextColor = Color.Black,
            unfocusedBorderColor = Color.Gray,
            focusedBorderColor = splashBackground
        )
    )
}


@Composable
fun AuthFormShared(
    modifier: Modifier = Modifier,
    formContent: LazyListScope.() -> Unit,
    dialogContent: @Composable (() -> Unit)? = null,
    designTokens: DesignTokens
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .padding(all = designTokens.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        formContent()
    }

    dialogContent?.invoke()
}

@Composable
fun ButtonSharedLS(
    modifier: Modifier,
    buttonText: String,
    onClicked: () -> Unit,
    isLoading: Boolean,
    isCancel: Boolean = false,
    designTokens: DesignTokens
) {
    val background = if (isCancel) Color.White else loginButtonBackground
    val border = if (isCancel) loginButtonBackground else Color.Transparent
    val textColor = if (isCancel) loginButtonBackground else Color.White
    OutlinedButton(
        modifier = modifier,
        onClick = onClicked,
        enabled = !isLoading,
        border = BorderStroke(width = 1.dp, color = border),
        colors = ButtonDefaults.buttonColors(
            containerColor = background,
            disabledContainerColor = loginButtonBackground.copy(alpha = 0.7f)
        )
    ) {
        if (isLoading && buttonText != "Cancelar") {
            CircularProgressIndicator(
                modifier = Modifier.size(designTokens.components.bottomBarIconSize),
                color = loginButtonTextColor,
                strokeWidth = designTokens.components.separatorWidth
            )
        } else {
            Text(
                text = buttonText,
                color = textColor,
                fontSize = designTokens.typography.textButtonFabFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,

                )
        }
    }

}

@Composable
fun RegisterOrLogInText(
    isLogin: Boolean,
    onRegisterClicked: () -> Unit,
    onLoginClicked: () -> Unit,
    designTokens: DesignTokens
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        if (isLogin) {
            Text(
                text = "¿No tienes una cuenta? ",
                color = Color.Black,
                fontSize = designTokens.typography.bodyFontSize,
                modifier = Modifier.alignByBaseline()
            )
            Spacer(modifier = Modifier.padding(horizontal = 5.dp))
            Text(
                text = "Regístrate",
                color = splashBackground,
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.bodyFontSize,
                modifier = Modifier
                    .clickable { onRegisterClicked() }
                    .alignByBaseline()
            )
        } else {
            Text(
                text = "¿Ya tienes cuenta? ",
                color = Color.Black,
                fontSize = designTokens.typography.bodyFontSize,
                modifier = Modifier.alignByBaseline()
            )
            Spacer(modifier = Modifier.padding(horizontal = 5.dp))
            Text(
                text = "Iniciar Sesión",
                color = splashBackground,
                fontWeight = FontWeight.Bold,
                fontSize = designTokens.typography.bodyFontSize,
                modifier = Modifier
                    .clickable { onLoginClicked() }
                    .alignByBaseline()
            )
        }
    }
}

@Composable
fun HeaderLS(
    isLogin: Boolean,
    designTokens: DesignTokens
) {
    val title = if (isLogin) "Bienvenido a DailyBox" else "Crear Cuenta"
    val description = if (isLogin) "Inicia sesión para continuar" else "Únete a DailyBox"
    val size = Modifier.size(size = designTokens.components.mainIconSize)
    val iconColor = splashBackground

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size = designTokens.components.mainIconSize * 1.5f) // Adjusted relative to main size
                .background(color = authIconBackground, shape = CircleShape)
                .padding(all = 16.dp)
        ) {
            if (isLogin) {
                Image(
                    painter = painterResource(Res.drawable.splash),
                    contentDescription = title,
                    colorFilter = ColorFilter.tint(color = iconColor),
                    modifier = size
                )
            } else {
                Icon(
                    imageVector = Icons.Default.PersonAdd,
                    modifier = size,
                    tint = iconColor,
                    contentDescription = title
                )
            }
        }

        Text(
            text = title,
            fontSize = designTokens.typography.primaryContentFontSize,
            fontWeight = FontWeight.Bold,
            color = authTitleColor,
            textAlign = TextAlign.Center,
            lineHeight = designTokens.typography.primaryContentFontSize * 1.2f
        )

        Text(
            text = description,
            fontSize = designTokens.typography.bodyFontSize,
            fontWeight = FontWeight.Normal,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}

