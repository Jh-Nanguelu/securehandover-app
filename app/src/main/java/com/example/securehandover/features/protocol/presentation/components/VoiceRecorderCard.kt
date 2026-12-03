package com.example.securehandover.features.protocol.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*

@Composable
fun VoiceRecorderCard(
    isRecording: Boolean,
    hasRecording: Boolean,
    onToggleRecording: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(if (isRecording) Risk else ExitColor)
                    .clickable(onClick = onToggleRecording),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_mic),
                    contentDescription = "Micrófono",
                    tint = if (isRecording) RiskText else ActionGreen,
                    modifier = Modifier.size(32.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf(12, 24, 18, 32, 20, 28, 14, 22, 30, 16, 26, 12).forEach { heightDp ->
                    Box(
                        modifier = Modifier
                            .width(4.dp)
                            .height(heightDp.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(
                                if (isRecording || hasRecording) ActionGreen
                                else SecondaryText.copy(alpha = 0.4f)
                            )
                    )
                }
            }

            Text(
                text = when {
                    isRecording -> "Grabando firma de voz… toca para detener"
                    hasRecording -> "Audio listo · puedes volver a grabar o finalizar"
                    else -> "Toca el micrófono para grabar la firma de voz"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = if (isRecording || hasRecording) ActionGreen else SecondaryText
            )
        }
    }
}