package com.example.securehandover.features.handovers.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.handovers.domain.model.OfferItem

@Composable
fun PendingOfferCard(
    offer: OfferItem,
    isProcessing: Boolean,
    formatMxn: (Double) -> String,
    onAcceptClick: () -> Unit,
    onRejectClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (offer.isSeller) "OFERTA RECIBIDA" else "OFERTA ENVIADA",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ActionGreen
                )

                AppStatusTag(
                    text = if (offer.isSeller) "Requiere respuesta" else "Esperando al vendedor",
                    containerColor = if (offer.isSeller) ExitColor else Resume,
                    contentColor = if (offer.isSeller) ActionGreen else SecondaryText
                )
            }

            Text(
                text = offer.listingTitle,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "Oferta: ${formatMxn(offer.offerAmount)}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                    Text(
                        text = if (offer.paymentMethod == "escrow") {
                            "Pago digital en custodia · Total ${formatMxn(offer.totalAmount)}"
                        } else {
                            "Efectivo presencial · Total ${formatMxn(offer.totalAmount)}"
                        },
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }

            Text(
                text = if (offer.isSeller) {
                    "Comprador: ${offer.counterpartName}${if (offer.counterpartVerified) " · INE verificada" else ""}"
                } else {
                    "Vendedor: ${offer.counterpartName}${if (offer.counterpartVerified) " · INE verificada" else ""}"
                },
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ActionGreen
            )

            if (offer.isSeller) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onRejectClick,
                        enabled = !isProcessing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text(
                            text = "Rechazar",
                            color = RiskText,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = onAcceptClick,
                        enabled = !isProcessing,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
                    ) {
                        Text(
                            text = if (isProcessing) "Procesando…" else "Aceptar oferta",
                            color = Color.White,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}