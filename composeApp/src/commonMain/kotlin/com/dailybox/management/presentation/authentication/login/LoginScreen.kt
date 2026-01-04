package com.dailybox.management.presentation.authentication.login

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.dailybox.management.presentation.authentication.shared.AuthFormShared
import com.dailybox.management.presentation.authentication.shared.ButtonSharedLS
import com.dailybox.management.presentation.authentication.shared.HeaderLS
import com.dailybox.management.presentation.authentication.shared.InputDataShared
import com.dailybox.management.presentation.authentication.shared.InputShared
import com.dailybox.management.presentation.authentication.shared.RegisterOrLogInText
import com.dailybox.management.presentation.theme.AppDesign

import com.dailybox.management.presentation.theme.DesignTokens
import com.dailybox.management.presentation.theme.appBackgroundColor
import com.dailybox.management.presentation.theme.getAppDesignTokens
import com.dailybox.management.presentation.theme.inputIconErrorColor
import com.dailybox.management.util.DeviceConfiguration
import com.dailybox.management.util.ToastDurationType
import com.dailybox.management.util.ToastManager
import org.koin.compose.koinInject


@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel,
    onRegisterClicked: () -> Unit,
    onNavigateToHome: () -> Unit,
    windowSizeClass: WindowSizeClass
) {

    LaunchedEffect(Unit) {
        loginViewModel.resetState()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = appBackgroundColor)
            .safeContentPadding(), contentAlignment = Alignment.Center
    ) {
        LoginBody(
            windowSizeClass = windowSizeClass,
            loginViewModel = loginViewModel,
            onRegisterClicked = onRegisterClicked,
            onNavigateToHome = onNavigateToHome
        )

    }
}

@Composable
fun LoginBody(
    windowSizeClass: WindowSizeClass,
    loginViewModel: LoginViewModel,
    onRegisterClicked: () -> Unit,
    onNavigateToHome: () -> Unit
) {
    val loginUIState by loginViewModel.loginUIState.collectAsState()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val deviceConfiguration =
        DeviceConfiguration.fromWindowSizeClass(windowSizeClass = windowSizeClass)

    when (deviceConfiguration) {
        DeviceConfiguration.MOBILE_PORTRAIT -> {
            AuthFormContent(
                isCompact = true,
                loginUIState = loginUIState,
                loginViewModel = loginViewModel,
                onRegisterClicked = onRegisterClicked,
                onNavigateToHome = onNavigateToHome,
                designTokens = designTokens
            )
        }

        DeviceConfiguration.MOBILE_LANDSCAPE -> {
            val landscapeTokens = AppDesign.Compact
            
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
            ) {
                Box(
                    modifier = Modifier.weight(weight = 1f),
                    contentAlignment = Alignment.Center
                ) {
                    HeaderLS(isLogin = true, designTokens = landscapeTokens)
                }

                Box(
                    modifier = Modifier.weight(weight = 1f),
                    contentAlignment = Alignment.Center
                ) {
                    AuthFormContent(
                        isCompact = false,
                        loginUIState = loginUIState,
                        loginViewModel = loginViewModel,
                        onRegisterClicked = onRegisterClicked,
                        onNavigateToHome = onNavigateToHome,
                        designTokens = landscapeTokens,
                    )
                }
            }

        }

        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE,
        DeviceConfiguration.DESKTOP -> {
            Box(modifier = Modifier.widthIn(max = 540.dp)) {
                AuthFormContent(
                    modifier = Modifier.padding(top = 48.dp),
                    isCompact = true,
                    loginUIState = loginUIState,
                    loginViewModel = loginViewModel,
                    onRegisterClicked = onRegisterClicked,
                    onNavigateToHome = onNavigateToHome,
                    designTokens = designTokens
                )
            }
        }
    }


}

@Composable
fun AuthFormContent(
    modifier: Modifier = Modifier,
    isCompact: Boolean,
    loginUIState: LoginUIState,
    loginViewModel: LoginViewModel,
    onRegisterClicked: () -> Unit,
    onNavigateToHome: () -> Unit,
    designTokens: DesignTokens
) {
    val toastManager: ToastManager = koinInject()
    val userNameError = loginUIState.usernameError
    val passwordError = loginUIState.passwordError
    val isLoading = loginUIState.loginProcessState == ProcessState.Loading
    val isError = loginUIState.isError

    val handleLogin = {
        loginViewModel.onLoginClicked(
            onNavigateToHome = {
                toastManager.showToast("Inicio de sesión exitoso", ToastDurationType.SHORT)
                onNavigateToHome()
            },
            onError = {
                toastManager.showToast("Credenciales incorrectas", ToastDurationType.LONG)
            }
        )
    }

    AuthFormShared(
        modifier = modifier,
        designTokens = designTokens,
        formContent = {
            if (isCompact) {
                item { HeaderLS(isLogin = true, designTokens = designTokens) }
            }
            item {
                InputShared(
                    inputDataShared = InputDataShared(
                        value = loginUIState.username,
                        warningError = userNameError,
                        placeholder = "Usuario",
                        icon = Icons.Default.Person,
                        isLoading = isLoading,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        onValueChange = { newValue ->
                            loginViewModel.onUsernameChanged(username = newValue)
                        },
                    )
                )
            }
            item {
                    InputShared(
                        inputDataShared = InputDataShared(
                            value = loginUIState.password,
                            warningError = passwordError,
                            placeholder = "Contraseña",
                            icon = Icons.Default.Lock,
                            isPassword = true,
                            isLoading = isLoading,
                            onValueChange = { newValue ->
                                loginViewModel.onPasswordChanged(password = newValue)
                            },
                            keyboardOptions = KeyboardOptions(
                                imeAction = ImeAction.Done
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    handleLogin()
                                }
                            )
                        )
                    )
            }
            item {
                ButtonSharedLS(
                    modifier = Modifier.fillMaxWidth(),
                    buttonText = "Iniciar sesión",
                    onClicked = {
                        handleLogin()
                    },
                    isLoading = isLoading,
                    designTokens = designTokens
                )
            }
            if (!loginUIState.hasExistingUser) {
                item {
                    RegisterOrLogInText(
                        isLogin = true,
                        onLoginClicked = {},
                        onRegisterClicked = {
                            if (!isLoading) {
                                onRegisterClicked()
                            }
                        },
                        designTokens = designTokens
                    )
                }
            }
            item {
                Spacer(modifier = Modifier.height(32.dp))
                AppAuthor()
            }
        },
        dialogContent = if (isError) {
            { WarningDialog(onDismissRequest = { loginViewModel.disableError() }) }
        } else null
    )
}

@Composable
fun AppAuthor() {
    Text(
        text = "Desarrollado por JunaxerDev",
        style = MaterialTheme.typography.bodySmall.copy(
            color = Color.Black.copy(alpha = 0.8f),
            fontWeight = FontWeight.Medium
        ),
        modifier = Modifier.fillMaxWidth(),
        textAlign = TextAlign.Center
    )
}


@Composable
fun WarningDialog(onDismissRequest: () -> Unit) {
    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false
        ),
        content = {
            Column(
                modifier = Modifier
                    .padding(horizontal = 32.dp)
                    .background(color = Color.White, shape = MaterialTheme.shapes.medium)
                    .padding(all = 16.dp),
                verticalArrangement = Arrangement.spacedBy(space = 15.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(size = 60.dp)
                        .background(color = inputIconErrorColor, shape = CircleShape)
                        .padding(all = 16.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(size = 25.dp)
                            .background(color = Color.White, shape = CircleShape)
                            .padding(all = 5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Error",
                            modifier = Modifier.size(size = 20.dp),
                            tint = inputIconErrorColor
                        )

                    }

                }


                Text(
                    text = "Error de Inicio de Sesión",
                    fontSize = 20.sp,
                    color = Color.Black,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Credenciales incorrectas. Inténtelo de nuevo.",
                    fontSize = 17.sp,
                    color = Color.Gray,
                    textAlign = TextAlign.Center
                )


                Button(
                    modifier = Modifier.width(width = 250.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = inputIconErrorColor
                    ),
                    onClick = {
                        onDismissRequest()
                    }
                ) {
                    Text(
                        text = "Cerrar",
                        fontSize = 17.sp,
                        color = Color.White
                    )
                }

            }

        }
    )
}
