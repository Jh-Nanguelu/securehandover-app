package com.example.securehandover.features.handovers.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.handovers.domain.model.Handover
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage

private data class StepCopy(
    val badge: String,
    val nextTitle: String,
    val nextDescription: String
)

private fun resolveStepCopy(status: String, currentStep: Int): StepCopy = when {
    status == "completed" -> StepCopy(
        badge = "Entrega certificada",
        nextTitle = "Protocolo finalizado",
        nextDescription = "El acta digital fue emitida con evidencia fotográfica y firma de voz."
    )
    status == "disputed_frozen" -> StepCopy(
        badge = "Congelado por disputa",
        nextTitle = "En revisión de soporte",
        nextDescription = "Los fondos y el expediente permanecen resguardados hasta su resolución."
    )
    currentStep <= 1 -> StepCopy(
        badge = "Validación pendiente",
        nextTitle = "Siguiente paso: validar ubicación",
        nextDescription = "En el punto de encuentro, activa tu GPS para iniciar el protocolo presencial."
    )
    currentStep == 2 -> StepCopy(
        badge = "Paso 2/4 · Inspección",
        nextTitle = "Siguiente paso: inspección física",
        nextDescription = "Verifica el estado del artículo y confirma la lista de revisión en persona."
    )
    currentStep == 3 -> StepCopy(
        badge = "Paso 3/4 · Evidencia",
        nextTitle = "Siguiente paso: evidencia fotográfica",
        nextDescription = "Toma las fotografías del artículo en el punto de encuentro."
    )
    else -> StepCopy(
        badge = "Paso 4/4 · Firma de voz",
        nextTitle = "Siguiente paso: firma de voz",
        nextDescription = "Graba la declaración final para cerrar el trato y liberar el pago."
    )
}

@Composable
fun HandoverSummaryCard(
    handover: Handover,
    isCompleted: Boolean,
    formatMxn: (Double) -> String,
    onContinueClick: () -> Unit
) {
    val stepCopy = resolveStepCopy(handover.status, handover.currentStep)
    val counterpart = if (handover.isSeller) handover.buyer else handover.seller
    val counterpartName = counterpart?.visibleName?.ifBlank { "Usuario" } ?: "Usuario"
    val isVerified = counterpart?.isIdentityVerified ?: true
    val agreedAmount = handover.offer?.offerAmount?.takeIf { it > 0.0 }
        ?: handover.listing?.priceMxn
        ?: 0.0
    val meetingLocation = handover.listing?.locationZone?.takeIf { it.isNotBlank() }
        ?: handover.publicMeetingPoint?.name?.takeIf { it.isNotBlank() }
        ?: "Punto seguro acordado"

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
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AppStatusTag(
                text = stepCopy.badge,
                iconPainter = painterResource(id = R.drawable.ic_border_flower),
                containerColor = if (isCompleted) ExitColor else Resume,
                contentColor = if (isCompleted) ActionGreen else SecondaryText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val coverUrl = handover.listing?.coverImageUrl
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFE2DDD7)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!coverUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = coverUrl,
                            contentDescription = handover.listing.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = null,
                            tint = SecondaryText,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = handover.listing?.title ?: "Traspaso",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    Text(
                        text = formatMxn(agreedAmount),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )

                    Text(
                        text = "${handover.handoverCode}   ·   ${if (handover.isSeller) "Vendiendo" else "Comprando"}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText
                    )
                }
            }

            Text(
                text = "Con $counterpartName${if (isVerified) " · Identidad verificada" else ""}",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = ActionGreen
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Resume)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Punto de encuentro acordado",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = SecondaryText
                    )

                    Text(
                        text = meetingLocation,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    if (handover.offer != null) {
                        Text(
                            text = if (handover.offer.paymentMethod == "escrow") {
                                "Pago digital en custodia"
                            } else {
                                "Pago en efectivo presencial"
                            },
                            fontSize = 12.sp,
                            color = SecondaryText
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    Text(
                        text = "Cita aceptada por ambos",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionGreen
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stepCopy.nextTitle,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

                Text(
                    text = stepCopy.nextDescription,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 16.sp
                )
            }

            if (!isCompleted) {
                AppButton(
                    text = "Ver cita y continuar",
                    onClick = onContinueClick,
                    iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                    containerColor = ActionGreen,
                    contentColor = SurfaceColor,
                    cornerRadius = 14.dp
                )
            }
        }
    }
}