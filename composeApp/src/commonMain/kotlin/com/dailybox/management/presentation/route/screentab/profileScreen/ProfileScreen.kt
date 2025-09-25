package com.dailybox.management.presentation.route.screentab.profileScreen


import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens

@Composable
fun ProfileScreen(modifier: Modifier = Modifier, windowSizeClass: WindowSizeClass) {
    Box(modifier = modifier) {
        ProfileBody(windowSizeClass = windowSizeClass,)
    }
}

@Composable
fun ProfileBody(windowSizeClass: WindowSizeClass) {

    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(all = designTokens.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            ChangePasswordCard(designTokens = designTokens)
        }
        item {
            Logout(designTokens = designTokens)
        }
    }
}

@Composable
fun Logout(designTokens: DesignTokens) {
    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {},
        designTokens = designTokens
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.contentSpacing),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(space = designTokens.spacing.horizontalSpacing)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Cerrar Sesión",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(size = designTokens.components.iconCardSize)
            )
            Column {
                Text(
                    text = "Cerrar Sesión",
                    fontSize = designTokens.typography.bodyFontSize,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.SansSerif,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Salir de la aplicación",
                    fontSize = designTokens.typography.supportingContentFontSize,
                    color = Color.Gray,
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Normal
                )
            }
        }
    }
}

@Composable
fun ChangePasswordCard(designTokens: DesignTokens) {
    SharedCardDesign(
        modifier = Modifier.fillMaxWidth(),
        designTokens = designTokens
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = designTokens.spacing.screenPadding),
            verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Cambiar Contraseña",
                fontSize = designTokens.typography.headerTitleFontSize,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.SansSerif,
                modifier = Modifier.padding(bottom = designTokens.spacing.contentSpacing)
            )
            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = "",
                    text = "Contraseña Actual",
                    placeholder = "Ingrese su contraseña actual",
                    onValueChange = { },
                    designTokens = designTokens
                )

            )


            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = "",
                    text = "Nueva Contraseña",
                    placeholder = "Ingrese la nueva Contraseña",
                    onValueChange = { },
                    designTokens = designTokens
                )
            )


            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = "",
                    text = "Confirmar Nueva Contraseña",
                    placeholder = "Confirme la nueva Contraseña",
                    onValueChange = { },
                    designTokens = designTokens
                )

            )
            ButtonSharedLS(
                modifier = Modifier.fillMaxWidth(),
                buttonText = "Cambiar Contraseña",
                onClicked = {},
                isLoading = false,
                designTokens = designTokens
            )
        }
    }
}



