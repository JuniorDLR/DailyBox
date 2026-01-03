package com.dailybox.management.presentation.authentication.signup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.windowsizeclass.WindowSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.dailybox.management.presentation.authentication.login.ProcessState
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
import com.dailybox.management.util.DeviceConfiguration
import com.dailybox.management.util.ToastDurationType
import com.dailybox.management.util.ToastManager
import org.koin.compose.koinInject

@Composable
fun SignUpScreen(
    sigUpViewModel: SigUpViewModel,
    onLoginClicked: () -> Unit,
    windowSizeClass: WindowSizeClass,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = appBackgroundColor)
            .safeContentPadding(), contentAlignment = Alignment.Center
    ) {
        SignUpBody(
            windowSizeClass = windowSizeClass,
            sigUpViewModel = sigUpViewModel,
            onLoginClicked = onLoginClicked,
        )
    }
}


@Composable
fun SignUpFormContent(
    isCompact: Boolean,
    signUpUIState: SignUpUIState,
    sigUpViewModel: SigUpViewModel,
    designTokens: DesignTokens,
    onLoginClicked: () -> Unit,
    modifier: Modifier = Modifier
) {
    val toastManager: ToastManager = koinInject()
    val userName = signUpUIState.username
    val usernameError = signUpUIState.usernameError

    val password = signUpUIState.password
    val passwordError = signUpUIState.passwordError

    val confirmPassword = signUpUIState.confirmPassword
    val confirmPasswordError = signUpUIState.confirmPasswordError

    val isLoading = signUpUIState.signUpProcessState == ProcessState.Loading

    val handleSignUp = { sigUpViewModel.onSignUpClicked(onNavigateToLogin = {
            toastManager.showToast("Cuenta creada exitosamente", ToastDurationType.SHORT)
            onLoginClicked()
        })
    }

    AuthFormShared(
        modifier = modifier,
        designTokens = designTokens,
        formContent = {
            item {
                if (isCompact) {
                    HeaderLS(isLogin = false, designTokens = designTokens)
                }
            }
            item {
                InputShared(
                    inputDataShared = InputDataShared(
                        value = userName,
                        placeholder = "Nombre de usuario",
                        warningError = usernameError,
                        icon = Icons.Default.Person,
                        isLoading = isLoading,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        onValueChange = { newValue ->
                            sigUpViewModel.onUsernameChanged(username = newValue)
                        }
                    )
                )
            }
            item {
                InputShared(
                    inputDataShared = InputDataShared(
                        value = password,
                        placeholder = "Contraseña",
                        warningError = passwordError,
                        isPassword = true,
                        icon = Icons.Default.Lock,
                        isLoading = isLoading,
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Next
                        ),
                        onValueChange = { newValue ->
                            sigUpViewModel.onPasswordChanged(password = newValue)
                        }
                    ))
            }
            item {
                InputShared(
                    inputDataShared = InputDataShared(
                        value = confirmPassword,
                        placeholder = "Confirmar contraseña",
                        warningError = confirmPasswordError,
                        isPassword = true,
                        icon = Icons.Default.Lock,
                        isLoading = isLoading,
                        onValueChange = { newValue ->
                            sigUpViewModel.onConfirmPasswordChanged(confirmPassword = newValue)
                        },
                        keyboardOptions = KeyboardOptions(
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = {
                                handleSignUp()
                            }
                        )
                    ))
            }
            item {
                ButtonSharedLS(
                    modifier = Modifier.fillMaxWidth(),
                    buttonText = "Crear cuenta",
                    onClicked = {
                        handleSignUp()
                    },
                    isLoading = isLoading,
                    designTokens = designTokens
                )
            }
            item {
                RegisterOrLogInText(
                    isLogin = false,
                    onLoginClicked = {
                        if (!isLoading) {
                            onLoginClicked()
                        }
                    },
                    onRegisterClicked = {},
                    designTokens = designTokens
                )
            }
        }
    )

}

@Composable
fun SignUpBody(
    sigUpViewModel: SigUpViewModel,
    onLoginClicked: () -> Unit,
    windowSizeClass: WindowSizeClass,
) {
    val signUpUIState by sigUpViewModel.signUpUIState.collectAsState()
    val designTokens = getAppDesignTokens(windowSizeClass = windowSizeClass)
    val deviceConfiguration =
        DeviceConfiguration.fromWindowSizeClass(windowSizeClass = windowSizeClass)

    when (deviceConfiguration) {
        DeviceConfiguration.MOBILE_PORTRAIT -> {
            SignUpFormContent(
                isCompact = true,
                signUpUIState = signUpUIState,
                sigUpViewModel = sigUpViewModel,
                designTokens = designTokens,
                onLoginClicked = onLoginClicked,
            )
        }

        DeviceConfiguration.MOBILE_LANDSCAPE -> {
            val landscapeTokens = AppDesign.Compact

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(weight = 1f),
                    contentAlignment = Alignment.Center
                ) {
                    HeaderLS(isLogin = false, designTokens = landscapeTokens)
                }

                Box(
                    modifier = Modifier.weight(weight = 1f),
                    contentAlignment = Alignment.Center
                ) {
                    SignUpFormContent(
                        isCompact = false,
                        signUpUIState = signUpUIState,
                        sigUpViewModel = sigUpViewModel,
                        designTokens = landscapeTokens,
                        onLoginClicked = onLoginClicked,
                    )
                }

            }

        }

        DeviceConfiguration.TABLET_PORTRAIT,
        DeviceConfiguration.TABLET_LANDSCAPE,
        DeviceConfiguration.DESKTOP -> {
            Box(modifier = Modifier.widthIn(max = 540.dp)) {
                SignUpFormContent(
                    modifier = Modifier.padding(top = 48.dp),
                    signUpUIState = signUpUIState,
                    sigUpViewModel = sigUpViewModel,
                    designTokens = designTokens,
                    onLoginClicked = onLoginClicked,
                    isCompact = true
                )
            }
        }
    }


}

