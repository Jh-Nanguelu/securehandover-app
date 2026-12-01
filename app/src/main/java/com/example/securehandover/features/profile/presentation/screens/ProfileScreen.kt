package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.auth.presentation.viewmodel.AuthViewModel
import com.example.securehandover.features.profile.presentation.components.ProfileOptionItem
import com.example.securehandover.features.profile.presentation.components.ProfileStatItem
import java.util.Locale

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onVerifyIdentityClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val identityStatus by viewModel.identityStatus.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
        viewModel.loadIdentityStatus()
    }

    val isIdentityVerified = identityStatus?.first ?: (userProfile?.isIdentityVerified == true)
    val verificationStatus = identityStatus?.second ?: "unsubmitted"

    val verificationLabel = when {
        isIdentityVerified -> "Identidad verificada"
        verificationStatus == "in_review" -> "Identidad en revisión"
        else -> "Identidad pendiente · Verificar INE/Selfie"
    }

    val reputationFormatted = remember(userProfile?.reputationScore) {
        val score = userProfile?.reputationScore ?: 0.0
        "${String.format(Locale.US, "%.1f", score)} ★"
    }

    val totalHandovers = (userProfile?.activeHandoversCount ?: 0) + (userProfile?.certifiedHandoversCount ?: 0)

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "01 / MI PERFIL",
                roleText = "Usuario"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Tu identidad y reputación.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Gestiona tus datos personales, verificación de identidad y preferencias.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            // Tarjeta de usuario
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
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(ExitColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = userProfile?.displayName?.take(2)?.uppercase() ?: "US",
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActionGreen
                        )
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = userProfile?.displayName ?: "Usuario",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )

                        Text(
                            text = userProfile?.email.orEmpty(),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Normal,
                            color = SecondaryText
                        )
                    }

                    AppStatusTag(
                        text = verificationLabel,
                        iconPainter = painterResource(id = R.drawable.ic_shield_check),
                        containerColor = ExitColor,
                        contentColor = ActionGreen,
                        iconSize = 16.dp,
                        cornerRadius = 10.dp,
                        modifier = Modifier.clickable {
                            if (isIdentityVerified || verificationStatus == "in_review") {
                                onNavigateToRoute("identity_security")
                            } else {
                                onVerifyIdentityClick()
                            }
                        }
                    )
                }
            }

            // Estadísticas y reputación
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Resume)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    ProfileStatItem(
                        value = reputationFormatted,
                        label = "Reputación",
                        valueColor = ActionGreen
                    )
                    ProfileStatItem(
                        value = "$totalHandovers",
                        label = "Traspasos"
                    )
                    ProfileStatItem(
                        value = "${userProfile?.certifiedHandoversCount ?: 0}",
                        label = "Certificados"
                    )
                }
            }

            // Opciones del perfil
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    ProfileOptionItem(
                        iconRes = R.drawable.ic_user_round,
                        title = "Editar perfil",
                        subtitle = "Nombre visible y zona",
                        onClick = { onNavigateToRoute("edit_profile") }
                    )

                    HorizontalDivider(thickness = 1.dp, color = BorderColor)

                    ProfileOptionItem(
                        iconRes = R.drawable.ic_shield_check,
                        title = "Identidad y seguridad",
                        subtitle = "Estado de verificación y privacidad",
                        onClick = { onNavigateToRoute("identity_security") }
                    )

                    HorizontalDivider(thickness = 1.dp, color = BorderColor)

                    ProfileOptionItem(
                        iconRes = R.drawable.ic_plus_circle,
                        title = "Mis Publicaciones",
                        subtitle = "Anuncios activos y borradores",
                        onClick = { onNavigateToRoute("mis_publicaciones") }
                    )

                    HorizontalDivider(thickness = 1.dp, color = BorderColor)

                    ProfileOptionItem(
                        iconRes = R.drawable.ic_id_card,
                        title = "Mis actas digitales",
                        subtitle = "Documentos de tus traspasos",
                        onClick = { onNavigateToRoute("digital_certificates") }
                    )

                    HorizontalDivider(thickness = 1.dp, color = BorderColor)

                    ProfileOptionItem(
                        iconRes = R.drawable.ic_lock_keyhole,
                        title = "Métodos de pago",
                        subtitle = "Métodos guardados",
                        onClick = { onNavigateToRoute("payment_methods") }
                    )

                    HorizontalDivider(thickness = 1.dp, color = BorderColor)

                    ProfileOptionItem(
                        iconRes = R.drawable.ic_shield_check,
                        title = "Privacidad y avisos",
                        subtitle = "Notificaciones y visibilidad",
                        onClick = { onNavigateToRoute("privacy_settings") }
                    )

                    HorizontalDivider(thickness = 1.dp, color = BorderColor)

                    ProfileOptionItem(
                        iconRes = R.drawable.ic_flag,
                        title = "Centro de ayuda",
                        subtitle = "Preguntas frecuentes y soporte",
                        onClick = { onNavigateToRoute("help_center") }
                    )
                }
            }

            // Botón de cierre de sesión
            OutlinedButton(
                onClick = { viewModel.logout(onLogoutClick) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RiskText.copy(alpha = 0.4f)),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RiskText)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_flag),
                        contentDescription = null,
                        tint = RiskText,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Cerrar sesión",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}