package com.example.securehandover.features.handovers.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.*

private val PROTOCOL_STEPS = listOf(
    "01  Ubicación de ambos en el punto",
    "02  Inspección física y autorización",
    "03  Escaneo y evidencia fotográfica",
    "04  Firma de voz del comprador"
)

@Composable
fun ProtocolGuideSection(
    hasCompletedHandovers: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .background(TrustGreen)
                .padding(20.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Tu entrega, paso a paso.",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )

                PROTOCOL_STEPS.forEach { stepText ->
                    Text(
                        text = stepText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextOnboarding
                    )
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = "El acta digital se genera al completar los cuatro pasos.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = TextOnboarding
                )
            }
        }

        if (!hasCompletedHandovers) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tus actas, en un solo lugar",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

                Text(
                    text = "Aún no tienes traspasos finalizados. Aquí aparecerán tus actas y calificaciones al cerrar una entrega.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }
        }
    }
}