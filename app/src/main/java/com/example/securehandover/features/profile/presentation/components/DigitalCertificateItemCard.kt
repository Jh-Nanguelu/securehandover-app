package com.example.securehandover.features.profile.presentation.components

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
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.profile.domain.model.DigitalCertificate
import java.util.Locale

@Composable
fun DigitalCertificateItemCard(
    certificate: DigitalCertificate,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AppStatusTag(
                    text = certificate.certificateCode,
                    iconPainter = painterResource(id = R.drawable.ic_badge_check),
                    containerColor = ExitColor,
                    contentColor = ActionGreen
                )

                Text(
                    text = certificate.issuedAt.take(10),
                    fontSize = 11.sp,
                    color = SecondaryText
                )
            }

            Text(
                text = certificate.listing?.title ?: "Traspaso certificado",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )

            val priceText = certificate.listing?.priceMxn?.let {
                "$${String.format(Locale.US, "%,.2f", it)} MXN · "
            }.orEmpty()

            Text(
                text = "${priceText}Rol: ${certificate.role.ifBlank { "Participante" }} · Hash: ${certificate.certificateHash.take(16)}…",
                fontSize = 11.sp,
                color = SecondaryText
            )

            HorizontalDivider(color = BorderColor)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ver acta digital y descargar PDF",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ActionGreen
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_rigth),
                    contentDescription = null,
                    tint = ActionGreen,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}