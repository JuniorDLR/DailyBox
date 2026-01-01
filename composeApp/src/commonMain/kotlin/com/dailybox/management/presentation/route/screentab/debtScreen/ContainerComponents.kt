package com.dailybox.management.presentation.route.screentab.debtScreen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailybox.management.presentation.route.screentab.debtScreen.model.ContainerDebtUI

@Composable
fun ContainerSection() {
    Text(
        text = "Envases Pendientes",
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.SemiBold,
        textAlign = TextAlign.Start,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 16.dp)
    )
}

@Composable
fun ContainerTableHeader() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "Producto",
            modifier = Modifier.weight(1.5f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp
        )
        Text(
            text = "Cant.",
            modifier = Modifier.weight(0.7f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Fecha",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
        Text(
            text = "Acción",
            modifier = Modifier.weight(1f),
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF6B7280),
            fontSize = 13.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun ContainerTableRow(
    item: ContainerDebtUI,
    onReturnClicked: (ContainerDebtUI) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(all = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.productName,
            modifier = Modifier.weight(1.5f),
            color = Color(0xFF374151),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            overflow = TextOverflow.Ellipsis
        )

        Box(
            modifier = Modifier
                .weight(0.7f),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(size = 24.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF3F4F6))
                    .border(width = 1.dp, color = Color.Gray, shape = CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "${item.quantity}",
                    color = Color(0xFF4B5563),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Text(
            text = item.date,
            modifier = Modifier.weight(1f),
            color = Color(0xFF4B5563),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            textAlign = TextAlign.Center
        )

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            ReturnButton(
                onClick = { onReturnClicked(item) }
            )
        }
    }
}

@Composable
fun ReturnButton(
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        colors = ButtonDefaults.textButtonColors(
            containerColor = Color.White
        ),
        shape = RoundedCornerShape(size = 12.dp),
        border = BorderStroke(width = 1.dp, color = Color(0xFF07966a))
    ) {
        Text(
            text = "Devolver",
            color = Color(0xFF07966a),
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}
