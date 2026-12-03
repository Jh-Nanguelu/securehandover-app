package com.example.securehandover.features.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*

@Composable
fun ProfileMenuSectionCard(
    identitySubtitle: String,
    paymentSubtitle: String,
    onNavigateToRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            border = BorderStroke(1.dp, BorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                ProfileOptionItem(
                    iconRes = R.drawable.ic_shield_check,
                    title = "Identidad y seguridad",
                    subtitle = identitySubtitle,
                    onClick = { onNavigateToRoute("identity_security") }
                )

                HorizontalDivider(thickness = 1.dp, color = BorderColor)

                ProfileOptionItem(
                    iconRes = R.drawable.ic_plus_circle,
                    title = "Mis publicaciones",
                    subtitle = "Administra anuncios y borradores",
                    onClick = { onNavigateToRoute("mis_publicaciones") }
                )

                HorizontalDivider(thickness = 1.dp, color = BorderColor)

                ProfileOptionItem(
                    iconRes = R.drawable.ic_id_card,
                    title = "Mis actas digitales",
                    subtitle = "Documentos de las entregas certificadas",
                    onClick = { onNavigateToRoute("digital_certificates") }
                )

                HorizontalDivider(thickness = 1.dp, color = BorderColor)

                ProfileOptionItem(
                    iconRes = R.drawable.ic_lock_keyhole,
                    title = "Métodos de pago",
                    subtitle = paymentSubtitle,
                    onClick = { onNavigateToRoute("payment_methods") }
                )
            }
        }

        OutlinedButton(
            onClick = { onNavigateToRoute("privacy_settings") },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderColor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SurfaceColor,
                contentColor = PrimaryText
            )
        ) {
            Text(
                text = "Privacidad y notificaciones",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }

        OutlinedButton(
            onClick = { onNavigateToRoute("help_center") },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, BorderColor),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = SurfaceColor,
                contentColor = PrimaryText
            )
        ) {
            Text(
                text = "Centro de ayuda",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun ProfileLogoutFooter(
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Cerrar sesión",
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = RiskText,
            modifier = Modifier
                .clickable(onClick = onLogoutClick)
                .padding(vertical = 4.dp)
        )
        Text(
            text = "Perfil y datos verificados · SecureHandover",
            fontSize = 11.sp,
            color = SecondaryText
        )
    }
}