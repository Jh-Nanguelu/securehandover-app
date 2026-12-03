package com.example.securehandover.features.protocol.presentation.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.protocol.presentation.state.VoiceChallenge

@Composable
fun CompletedPrerequisitesPill() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(ExitColor)
            .padding(horizontal = 12.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_shield_check),
                contentDescription = null,
                tint = ActionGreen,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = "GPS, biometría y fotos completos",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = ActionGreen
            )
        }
    }
}

@Composable
fun DynamicVoiceChallengeCard(
    challenge: VoiceChallenge,
    formattedTimer: String,
    buyerFirstName: String,
    listingTitle: String,
    onRefreshChallenge: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF14452F)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "CÓDIGO DINÁMICO",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFFA7F3D0),
                    letterSpacing = 1.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Vigencia $formattedTimer",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFFA7F3D0)
                    )
                    Text(
                        text = "↻",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.clickable { onRefreshChallenge() }
                    )
                }
            }

            Text(
                text = challenge.displayCode,
                fontSize = 23.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.8.sp,
                color = Color.White
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.16f))

            Text(
                text = "“Soy $buyerFirstName. Recibí $listingTitle y comprobé su funcionamiento. Estoy conforme. Mi código es ${challenge.spokenCodeFragment}.”",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                lineHeight = 20.sp
            )
        }
    }
}

@Composable
fun InteractiveVoiceCaptureSection(
    isRecording: Boolean,
    hasAudioFile: Boolean,
    isPhraseValid: Boolean,
    liveTranscript: String,
    validationMessage: String?,
    onToggleRecord: () -> Unit,
    onRetryRecord: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "voice_wave")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "bar_pulse"
    )

    val barHeights = listOf(10, 18, 28, 16, 34, 22, 38, 18, 30, 14, 26, 20, 12)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(68.dp)
                .clip(CircleShape)
                .background(if (isRecording) Color(0xFFFEE2E2) else ExitColor)
                .clickable { onToggleRecord() },
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_shield_check),
                contentDescription = if (isRecording) "Detener grabación" else "Grabar voz",
                tint = if (isRecording) Color(0xFFDC2626) else ActionGreen,
                modifier = Modifier.size(28.dp)
            )
        }

        // Ecualizador visual
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.height(40.dp)
        ) {
            barHeights.forEachIndexed { idx, baseHeight ->
                val factor = if (isRecording) {
                    if (idx % 2 == 0) pulse else (1.25f - pulse).coerceAtLeast(0.35f)
                } else if (isPhraseValid) {
                    0.85f
                } else {
                    0.45f
                }
                Box(
                    modifier = Modifier
                        .width(3.5.dp)
                        .height((baseHeight * factor).dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            when {
                                isRecording -> Color(0xFFDC2626)
                                isPhraseValid -> ActionGreen
                                else -> Color(0xFFCBD5E1)
                            }
                        )
                )
            }
        }

        Text(
            text = when {
                isRecording -> "Grabando… lee la frase completa en voz alta"
                isPhraseValid -> "Firma de voz verificada · Lista para confirmar"
                hasAudioFile -> "Audio grabado · Verifica la lectura"
                else -> "Listo para grabar"
            },
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = when {
                isRecording -> Color(0xFFDC2626)
                isPhraseValid -> ActionGreen
                else -> SecondaryText
            }
        )

        if (liveTranscript.isNotBlank()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Resume)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Reconocido: “$liveTranscript”",
                    fontSize = 12.sp,
                    color = PrimaryText,
                    lineHeight = 16.sp
                )
            }
        }

        if (validationMessage != null) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isPhraseValid) ExitColor else Color(0xFFFEE2E2))
                    .padding(12.dp)
            ) {
                Text(
                    text = validationMessage,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isPhraseValid) ActionGreen else Color(0xFFB91C1C),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        if (hasAudioFile && !isRecording) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onRetryRecord) {
                    Text(
                        text = "Repetir",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionGreen
                    )
                }
            }
        }
    }
}

@Composable
fun VoiceGuidanceAndWarningCards() {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            border = BorderStroke(1.dp, BorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_shield_check),
                    contentDescription = null,
                    tint = SecondaryText,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Habla con claridad y sin interrupciones. Se graba audio, no una llamada. Podrás escucharlo antes de confirmar.",
                    fontSize = 11.sp,
                    color = SecondaryText,
                    lineHeight = 15.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFFFEF6E7))
                .padding(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_shield_check),
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier
                        .size(18.dp)
                        .padding(top = 2.dp)
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = "Firma solo si estás conforme",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF92400E)
                    )
                    Text(
                        text = "Esta grabación respalda el recibo de entrega. Si detectas un problema, congela la transacción antes de firmar.",
                        fontSize = 11.sp,
                        color = Color(0xFF92400E),
                        lineHeight = 15.sp
                    )
                }
            }
        }
    }
}