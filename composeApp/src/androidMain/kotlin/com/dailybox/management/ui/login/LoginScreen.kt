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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.R
import com.dailybox.management.ui.theme.authIconBackground
import com.dailybox.management.ui.theme.authTitleColor
import com.dailybox.management.ui.theme.loginButtonBackground
import com.dailybox.management.ui.theme.loginButtonTextColor
import com.dailybox.management.ui.theme.splashBackground

@Composable
fun LoginScreen(widthSizeClass: WindowWidthSizeClass) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = Color.White)
            .safeContentPadding(), contentAlignment = Alignment.Center
    ) {
        LoginBody(widthSizeClass)

    }
}

@Composable
fun LoginBody(widthSizeClass: WindowWidthSizeClass) {

    when (widthSizeClass) {
        WindowWidthSizeClass.Compact -> {
            AuthForm(true)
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
                    AuthForm(false)
                }
            }
        }
    }


}

@Composable
fun AuthForm(isCompact: Boolean) {
    var username by remember { mutableStateOf(value = "") }
    var password by remember { mutableStateOf(value = "") }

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
                value = username,
                placeholder = "Nombre de usuario",
                icon = Icons.Default.Person,
                onValueChange = { newValue ->
                    username = newValue
                })
        }
        item {
            InputLoginShared(
                value = password,
                placeholder = "Contraseña",
                icon = Icons.Default.Lock,
                isPassword = true,
                onValueChange = { newValue ->
                    password = newValue
                })
        }
        item {
            LoginButton()
        }
        item {
            RegisterText(onRegisterClick = {

            })
        }


    }
}

@Composable
fun AppAuthor() {
    Text(
        text = "Developed by JunaxerDev",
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
            text = "¿No tienes cuenta? ",
            color = Color.Black,
            fontSize = 16.sp,
            modifier = Modifier.alignByBaseline()
        )
        Spacer(modifier = Modifier.padding(horizontal = 5.dp))
        Text(
            text = "Registrarte",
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
fun LoginButton() {
    Box(modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = {},
            border = BorderStroke(width = 1.dp, color = Color.Transparent),
            colors = ButtonDefaults.buttonColors(
                containerColor = loginButtonBackground
            )
        ) {
            Text(text = "Iniciar Sesión", color = loginButtonTextColor, fontSize = 18.sp)
        }
    }
}

@Composable
fun InputLoginShared(
    value: String,
    placeholder: String,
    icon: ImageVector,
    isPassword: Boolean = false,
    onValueChange: (String) -> Unit
) {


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
        colors = OutlinedTextFieldDefaults.colors(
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
            text = "Bienvenido",
            fontSize = 36.sp,
            fontWeight = FontWeight.Bold,
            color = authTitleColor
        )

        Text(
            text = "Inicia sesión para continuar",
            fontSize = 18.sp,
            fontWeight = FontWeight.Normal,
            color = Color.Black.copy(alpha = 0.8f)
        )
    }
}