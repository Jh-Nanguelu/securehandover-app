package com.example.securehandover.features.protocol.presentation.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
fun EvidencePhotoSlotCard(
    title: String,
    subtitlePending: String,
    isCaptured: Boolean,
    @DrawableRes iconRes: Int,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCaptured) SurfaceColor else Resume
        ),
        border = BorderStroke(1.dp, if (isCaptured) ActionGreen else BorderColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isCaptured) ExitColor else SurfaceColor),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = iconRes),
                        contentDescription = null,
                        tint = if (isCaptured) ActionGreen else SecondaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                    Text(
                        text = if (isCaptured) "Capturada exitosamente" else subtitlePending,
                        fontSize = 12.sp,
                        fontWeight = if (isCaptured) FontWeight.Medium else FontWeight.Normal,
                        color = if (isCaptured) ActionGreen else SecondaryText
                    )
                }
            }

            Icon(
                painter = painterResource(
                    id = if (isCaptured) R.drawable.ic_badge_check else R.drawable.ic_plus_circle
                ),
                contentDescription = if (isCaptured) "Lista" else "Agregar foto",
                tint = if (isCaptured) ActionGreen else PrimaryText,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}