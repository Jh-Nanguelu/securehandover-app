package com.example.securehandover.features.offer.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.offer.domain.model.OfferListingSummary

@Composable
fun OfferListingCard(
    listing: OfferListingSummary?,
    isLoading: Boolean,
    formatMxn: (Double) -> String
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Resume),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceColor),
                    contentAlignment = Alignment.Center
                ) {
                    if (!listing?.coverImageUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = listing?.coverImageUrl,
                            contentDescription = listing?.title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = null,
                            tint = PrimaryText,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = listing?.title ?: if (isLoading) "Cargando artículo..." else "Publicación",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                    Text(
                        text = listing?.let { "Publicado en ${formatMxn(it.priceMxn)}" } ?: "—",
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }

            Icon(
                painter = painterResource(id = R.drawable.ic_lock_keyhole),
                contentDescription = null,
                tint = ActionGreen,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}