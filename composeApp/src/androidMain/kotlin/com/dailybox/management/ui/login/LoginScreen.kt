package com.dailybox.management.ui.login

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import com.dailybox.management.R
import com.dailybox.management.ui.theme.authIconBackground
import com.dailybox.management.ui.theme.authTitleColor
import com.dailybox.management.ui.theme.inputIconErrorColor
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.loginButtonTextColor
import com.dailybox.management.ui.theme.splashBackground

@Composable
fun LoginScreen(
    loginViewModel: LoginViewModel = hiltViewModel(),
    widthSizeClass: WindowWidthSizeClass
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .safeContentPadding(), contentAlignment = Alignment.Center
    ) {
        LoginBody(widthSizeClass, loginViewModel)

    }
}

@Composable
fun LoginBody(widthSizeClass: WindowWidthSizeClass, loginViewModel: LoginViewModel) {
    val loginUIState by loginViewModel.loginUIState.collectAsState()



    when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> {
            AuthForm(
                isCompact = true,
                loginUIState = loginUIState,
                loginViewModel = loginViewModel
            )
        }

        else -> {
            // PANTALLA ANCHA (Medium y Expanded):
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    Welcome()
                }

                Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                    AuthForm(
                        isCompact = false,
                        loginUIState = loginUIState,
                        loginViewModel = loginViewModel
                    )
                }
            }
        }
    }


}

@Composable
fun AuthForm(
    isCompact: Boolean,
    loginUIState: LoginUIState,
    loginViewModel: LoginViewModel
) {

    val userNameError = loginUIState.usernameError
    val passwordError = loginUIState.passwordError
    val loginProcessState = loginUIState.loginProcessState
    val isLoading = loginProcessState == LoginProcessState.Loading
    val isError = loginUIState.isError



    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (isCompact) {
            item { Welcome() }
        }
        item {
            InputLoginShared(
                inputLoginData = InputLoginData(
                    value = loginUIState.username,
                    warningError = userNameError,
                    placeholder = "Usuario",
                    icon = Icons.Default.Person,
                    isLoading = isLoading,
                    onValueChange = { newValue ->
                        loginViewModel.onUsernameChanged(username = newValue)
                    },
                )
            )
        }
        item {
            InputLoginShared(
                inputLoginData = InputLoginData(
                    value = loginUIState.password,
                    warningError = passwordError,
                    placeholder = "Contraseña",
                    icon = Icons.Default.Lock,
                    isPassword = true,
                    isLoading = isLoading,
                    onValueChange = { newValue ->
                        loginViewModel.onPasswordChanged(password = newValue)
                    },
                )
            )
        }

        item {
            LoginButton(
                isLoading = isLoading,
                onLoginClicked = {
                    loginViewModel.onLoginClicked(
                        onNavigateToHome = {}
                    )
                })
        }
        item {
            RegisterText(
                onRegisterClick = {})
        }
        item {
            Spacer(modifier = Modifier.height(32.dp))
            AppAuthor()
        }


    }
    if (isError) {
        WarningDialog(
            onDismissRequest = {
                loginViewModel.disableError()
            }
        )
    }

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
fun RegisterText(onRegisterClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "¿No tienes una cuenta? ",
            color = Color.Black,
            fontSize = 16.sp,
            modifier = Modifier.alignByBaseline()
        )
        Spacer(modifier = Modifier.padding(horizontal = 5.dp))
        Text(
            text = "Regístrate",
            color = splashBackground,
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            modifier = Modifier
                .clickable { onRegisterClick() }
                .alignByBaseline()
        )
    }
}


@Composable
fun LoginButton(onLoginClicked: () -> Unit, isLoading: Boolean) {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onLoginClicked,
            enabled = !isLoading,
            border = BorderStroke(width = 1.dp, color = Color.Transparent),
            colors = ButtonDefaults.buttonColors(
                containerColor = loginButtonBackground,
                disabledContainerColor = loginButtonBackground.copy(alpha = 0.7f)
            )
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = loginButtonTextColor,
                    strokeWidth = 3.dp
                )
            } else {
                Text(text = "Iniciar sesión", color = loginButtonTextColor, fontSize = 18.sp)
            }
        }

    }
}

@Composable
fun InputLoginShared(
    inputLoginData: InputLoginData
) {

    val (value,
        placeholder,
        warningError,
        isPassword,
        icon,
        isLoading,
        onValueChange) = inputLoginData

    OutlinedTextField(
        value,
        onValueChange,
        Modifier
            .fillMaxWidth(),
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
fun Welcome() {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(size = 128.dp)
                .background(color = authIconBackground, shape = CircleShape)
                .padding(all = 16.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.splash),
                contentDescription = "Logo",
                colorFilter = ColorFilter.tint(color = splashBackground),
                modifier = Modifier.size(size = 80.dp)
            )
        }

        Text(
            text = "Bienvenida a DailyBox",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = authTitleColor,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Inicia sesión para continuar",
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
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
