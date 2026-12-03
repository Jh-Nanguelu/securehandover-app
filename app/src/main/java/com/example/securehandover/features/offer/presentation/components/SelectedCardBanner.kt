package com.example.securehandover.features.offer.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard

@Composable
fun SelectedCardBanner(
    card: SavedPaymentCard?,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_id_card),
                    contentDescription = null,
                    tint = PrimaryText,
                    modifier = Modifier.size(22.dp)
                )

                if (card != null) {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "${if (card.isDebit) "Débito" else "Crédito"} ${card.brand.displayName} ••• ${card.last4}",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryText
                        )
                        Text(
                            text = "${card.holderName} · Vence ${card.expiryMonthYear}",
                            fontSize = 12.sp,
                            color = SecondaryText
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = "Sin tarjeta registrada",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Agrega una tarjeta de débito o crédito para ofertar",
                            fontSize = 12.sp,
                            color = SecondaryText
                        )
                    }
                }
            }

            Text(
                text = if (card != null) "Cambiar" else "Agregar",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ActionGreen
            )
        }
    }
}