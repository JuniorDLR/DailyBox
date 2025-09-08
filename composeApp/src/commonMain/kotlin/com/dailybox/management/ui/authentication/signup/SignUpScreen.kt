package com.dailybox.management.ui.authentication.signup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dailybox.management.ui.authentication.login.ProcessState
import com.dailybox.management.ui.authentication.shared.AuthFormShared
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.authentication.shared.HeaderLS
import com.dailybox.management.ui.authentication.shared.InputDataShared
import com.dailybox.management.ui.authentication.shared.InputShared
import com.dailybox.management.ui.authentication.shared.RegisterOrLogInText
import com.dailybox.management.ui.theme.DesignTokens
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.getAppDesignTokens
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun SignUpScreen(
    sigUpViewModel: SigUpViewModel = koinViewModel(),
    onLoginClicked: () -> Unit,
    widthSizeClass: WindowWidthSizeClass,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = appBackgroundColor)
            .safeContentPadding(), contentAlignment = Alignment.Center
    ) {
        SignUpBody(
            widthSizeClass = widthSizeClass,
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
    onLoginClicked: () -> Unit
) {

    val userName = signUpUIState.username
    val usernameError = signUpUIState.usernameError

    val password = signUpUIState.password
    val passwordError = signUpUIState.passwordError

    val confirmPassword = signUpUIState.confirmPassword
    val confirmPasswordError = signUpUIState.confirmPasswordError

    val isLoading = signUpUIState.signUpProcessState == ProcessState.Loading
    AuthFormShared(
        modifier = Modifier,
        formContent = {
            item {
                if (isCompact) {
                    HeaderLS(isLogin = false)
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
                        }
                    ))
            }
            item {
                ButtonSharedLS(
                    modifier = Modifier.fillMaxWidth(),
                    buttonText = "Crear cuenta",
                    onClicked = {
                        sigUpViewModel.onSignUpClicked(onLoginClicked)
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
                    onRegisterClicked = {}
                )
            }
        },
    )

}

@Composable
fun SignUpBody(
    sigUpViewModel: SigUpViewModel,
    onLoginClicked: () -> Unit,
    widthSizeClass: WindowWidthSizeClass,
) {
    val signUpUIState by sigUpViewModel.signUpUIState.collectAsState()
    val designTokens = getAppDesignTokens(widthSizeClass = widthSizeClass)
    when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> {
            SignUpFormContent(
                signUpUIState = signUpUIState,
                sigUpViewModel = sigUpViewModel,
                designTokens = designTokens,
                onLoginClicked = onLoginClicked,
                isCompact = true
            )
        }

        else -> {

            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(weight = 1f),
                    contentAlignment = Alignment.Center
                ) {
                    HeaderLS(isLogin = false)
                }

                Box(
                    modifier = Modifier.weight(weight = 1f),
                    contentAlignment = Alignment.Center
                ) {
                    SignUpFormContent(
                        signUpUIState = signUpUIState,
                        sigUpViewModel = sigUpViewModel,
                        designTokens = designTokens,
                        onLoginClicked = onLoginClicked,
                        isCompact = false
                    )
                }

            }

        }
    }


}

