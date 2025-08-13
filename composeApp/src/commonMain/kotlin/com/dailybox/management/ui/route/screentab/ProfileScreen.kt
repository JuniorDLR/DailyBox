package com.dailybox.management.ui.route.screentab

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.ui.authentication.shared.ButtonSharedLS
import com.dailybox.management.ui.theme.appBackgroundColor
import com.dailybox.management.ui.theme.splashBackground

@Composable
fun ProfileScreen(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize()) {
        ProfileBody()
    }
}

@Composable
fun ProfileBody() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(color = appBackgroundColor),
        contentPadding = PaddingValues(all = 16.dp),
        verticalArrangement = Arrangement.spacedBy(space = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        item {
            ChangePasswordCard()
        }
        item {
            Logout()
        }
    }
}

@Composable
fun Logout() {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        border = BorderStroke(width = 1.dp, color = Color.Transparent),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 10.dp)
                .clickable {},
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                contentDescription = "Cerrar Sesión",
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(24.dp)
            )
            Column {
                Text(
                    text = "Cerrar Sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.error
                )
                Text(
                    text = "Salir de la aplicación",
                    fontSize = 12.sp,
                    color = Color.Gray
                )
            }
        }
    }
}

@Composable
fun ChangePasswordCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 16.dp),
        border = BorderStroke(width = 1.dp, color = Color.Transparent),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 16.dp),
            verticalArrangement = Arrangement.spacedBy(space = 10.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = "Cambiar Contraseña",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(bottom = 4.dp)
            )


            InputTextProfile(
                modifier = Modifier.fillMaxWidth(),
                value = "",
                text = "Contraseña Actual",
                placeholder = "Ingrese su contraseña actual",
                onValueChange = { }

            )


            InputTextProfile(
                modifier = Modifier.fillMaxWidth(),
                value = "",
                text = "Nueva Contraseña",
                placeholder = "Ingrese la nueva Contraseña",
                onValueChange = { },
            )


            InputTextProfile(
                modifier = Modifier.fillMaxWidth(),
                value = "",
                text = "Confirmar Nueva Contraseña",
                placeholder = "Confirme la nueva Contraseña",
                onValueChange = { }

            )

            Spacer(modifier = Modifier.height(6.dp))

            ButtonSharedLS(
                buttonText = "Cambiar Contraseña",
                onClicked = {},
                isLoading = false,
            )
        }
    }
}


@Composable
fun InputTextProfile(
    modifier: Modifier,
    value: String,
    text: String,
    placeholder: String,
    onValueChange: (String) -> Unit,
    keyboardType: KeyboardType? = null,
    isLoading: Boolean = false,
    warningError: String? = null
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(space = 4.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(text = text, fontSize = 15.sp)
        OutlinedTextField(
            enabled = !isLoading,
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            maxLines = 1,
            minLines = 1,
            isError = warningError != null,
            value = value,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType ?: KeyboardType.Text
            ),
            placeholder = { Text(text = placeholder, color = Color.Gray.copy(alpha = 0.8f)) },
            onValueChange = { newValue ->
                onValueChange(newValue)
            },
            shape = RoundedCornerShape(size = 12.dp),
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
            colors = OutlinedTextFieldDefaults.colors(
                errorBorderColor = MaterialTheme.colorScheme.error,
                unfocusedTextColor = Color.Gray,
                focusedTextColor = Color.Black,
                unfocusedBorderColor = Color.Gray,
                focusedBorderColor = splashBackground
            )
        )
    }
}

