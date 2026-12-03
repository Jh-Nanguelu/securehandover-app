package com.example.securehandover.features.offer.presentation.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.*

@Composable
fun CostBreakdownCard(
    offerAmount: Double,
    certFee: Double,
    custodyFee: Double,
    totalAmount: Double,
    showCustodyFee: Boolean,
    formatMxn: (Double) -> String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            BreakdownRow(label = "Importe de la oferta", value = formatMxn(offerAmount))
            BreakdownRow(label = "Certificación presencial", value = formatMxn(certFee))

            AnimatedVisibility(visible = showCustodyFee) {
                BreakdownRow(label = "Comisión de custodia (3%)", value = formatMxn(custodyFee))
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 1.dp,
                color = BorderColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total en MXN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Text(
                    text = formatMxn(totalAmount),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = ActionGreen
                )
            }
        }
    }
}

@Composable
private fun BreakdownRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = SecondaryText)
        Text(text = value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
    }
}