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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.authentication.login.ProcessState
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.route.screentab.profileScreen.data.ProfileUIState
import com.dailybox.management.presentation.route.shared.CustomOutlinedTextField
import com.dailybox.management.presentation.route.shared.SharedCardDesign
import com.dailybox.management.presentation.route.shared.TextFieldData
import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.util.ToastDurationType
import com.dailybox.management.util.ToastManager
import org.koin.compose.getKoin

@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    windowSizeClass: WindowSizeClass,
    profileViewModel: ProfileViewModel,
    toastManager: ToastManager = getKoin().get(),
) {
    Box(modifier = modifier, contentAlignment = Alignment.TopCenter) {
        ProfileBody(
            windowSizeClass = windowSizeClass,
            profileViewModel = profileViewModel,
            toastManager = toastManager
        )
    }
}

@Composable
fun ProfileBody(
    windowSizeClass: WindowSizeClass,
    profileViewModel: ProfileViewModel,
    toastManager: ToastManager
) {

    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val profileUIState by profileViewModel.profileUIState.collectAsState()
    val isPasswordChangeSuccessful = profileUIState.isPasswordChangeSuccessful

    LazyColumn(
        modifier = Modifier.fillMaxWidth().widthIn(max = 800.dp),
        contentPadding = PaddingValues(all = designTokens.spacing.screenPadding),
        verticalArrangement = Arrangement.spacedBy(space = designTokens.spacing.verticalItemSpacing),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            ChangePasswordCard(
                designTokens = designTokens,
                profileViewModel = profileViewModel,
                profileUIState = profileUIState
            )
        }
        item {
            Logout(designTokens = designTokens, onLogout = {
                profileViewModel.onLogoutClicked()
            })
        }
    }
    if (isPasswordChangeSuccessful) {
        LaunchedEffect(isPasswordChangeSuccessful) {
            toastManager.showToast(
                message = "Contraseña cambiada exitosamente",
                toastDurationType = ToastDurationType.SHORT
            )
            profileViewModel.disableToast()
        }
    }
}

@Composable
fun Logout(
    designTokens: DesignTokens,
    onLogout: () -> Unit
) {
    SharedCardDesign(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onLogout),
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
fun ChangePasswordCard(
    designTokens: DesignTokens,
    profileUIState: ProfileUIState,
    profileViewModel: ProfileViewModel
) {
    val isLoading = profileUIState.profileProcessState == ProcessState.Loading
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
                    value = profileUIState.passwordFields.currentPassword,
                    text = "Contraseña Actual",
                    placeholder = "Ingrese su contraseña actual",
                    isLoading = isLoading,
                    designTokens = designTokens,
                    warningError = profileUIState.passwordFields.currentError,
                    keyboardType = KeyboardType.Password,
                    onValueChange = { currentPassword ->
                        profileViewModel.onCurrentPassword(currentPassword = currentPassword)
                    },
                )

            )


            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = profileUIState.passwordFields.newPassword,
                    text = "Nueva Contraseña",
                    placeholder = "Ingrese la nueva Contraseña",
                    designTokens = designTokens,
                    isLoading = isLoading,
                    warningError = profileUIState.passwordFields.newError,
                    isPassword = true,
                    keyboardType = KeyboardType.Password,
                    onValueChange = { newPassword ->
                        profileViewModel.onNewPassword(newPassword = newPassword)
                    },
                )
            )


            CustomOutlinedTextField(
                textFieldData = TextFieldData(
                    modifier = Modifier.fillMaxWidth(),
                    value = profileUIState.passwordFields.confirmPassword,
                    text = "Confirmar Nueva Contraseña",
                    placeholder = "Confirme la nueva Contraseña",
                    designTokens = designTokens,
                    isLoading = isLoading,
                    warningError = profileUIState.passwordFields.confirmError,
                    isPassword = true,
                    keyboardType = KeyboardType.Password,
                    isDone = true,
                    imeAction = ImeAction.Done,
                    onClick = {
                        profileViewModel.onChangePassword()
                    },
                    onValueChange = { confirmPassword ->
                        profileViewModel.onConfirmPasswordChanged(confirmPassword = confirmPassword)
                    },
                )

            )
            ButtonSharedLS(
                modifier = Modifier.fillMaxWidth(),
                buttonText = "Cambiar Contraseña",
                onClicked = profileViewModel::onChangePassword,
                isLoading = isLoading,
                designTokens = designTokens
            )
        }
    }
}



