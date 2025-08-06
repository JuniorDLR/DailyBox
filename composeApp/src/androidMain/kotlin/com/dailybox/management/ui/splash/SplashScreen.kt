package com.dailybox.management.ui.splash

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.R
import com.dailybox.management.ui.theme.splashBackground

@Composable
fun SplashScreen() {
    val infiniteTransition = rememberInfiniteTransition(label = "bounce_transition")

    // Animación más sutil similar al animate-bounce de Tailwind
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = -18f, // Distancia muy pequeña para rebote sutil
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = 600, // Duración más corta para rebote más rápido
                easing = EaseInOut // Easing más suave en lugar de EaseOutBounce
            ),
            repeatMode = RepeatMode.Reverse // Cambia la dirección en lugar de reiniciar
        ),
        label = "bounce_offset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = splashBackground),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(space = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .offset(y = bounceOffset.dp)
                    .size(size = 128.dp)
                    .background(color = Color.White, shape = CircleShape)
                    .padding(all = 16.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.splash),
                    contentDescription = "Logo",
                    modifier = Modifier.size(size = 80.dp)
                )
            }

            Text(
                text = "DailyBox",
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = "Gestión de Ventas Simplificada",
                fontSize = 18.sp,
                fontWeight = FontWeight.Normal,
                color = Color.White.copy(alpha = 0.8f)
            )
        }
    }
}

