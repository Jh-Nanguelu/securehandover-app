package com.example.securehandover.features.protocol.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.TextOnboarding
import com.example.securehandover.core.ui.theme.TrustGreen
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover

@Composable
fun GpsRangeStatusCard(
    handover: ProtocolHandover?,
    distanceMeters: Int?
) {
    val buyerName = handover?.buyerName ?: "Comprador"
    val sellerName = handover?.sellerName ?: "Vendedor"
    val buyerStatus = if (handover?.buyerGpsVerified == true) "verificado · en rango" else "pendiente de validar"
    val sellerStatus = if (handover?.sellerGpsVerified == true) "verificado · en rango" else "pendiente de validar"

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(TrustGreen)
            .padding(18.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = if (distanceMeters != null && distanceMeters <= 50) {
                            "Ubicación en rango"
                        } else {
                            "Verificación de cercanía"
                        },
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    Text(
                        text = "Radio requerido: menor a 15 m",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextOnboarding
                    )
                }

                Row(
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = distanceMeters?.toString() ?: "--",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White
                    )
                    Text(
                        text = "m",
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White,
                        modifier = Modifier.padding(bottom = 2.dp)
                    )
                }
            }

            HorizontalDivider(
                thickness = 1.dp,
                color = ActionGreen.copy(alpha = 0.5f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$buyerName · comprador",
                    fontSize = 12.sp,
                    color = TextOnboarding
                )
                Text(
                    text = buyerStatus,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$sellerName · vendedor",
                    fontSize = 12.sp,
                    color = TextOnboarding
                )
                Text(
                    text = sellerStatus,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.White
                )
            }
        }
    }
}