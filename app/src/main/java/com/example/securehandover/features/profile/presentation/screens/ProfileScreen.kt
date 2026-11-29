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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.auth.presentation.viewmodel.AuthViewModel

@Composable
fun ProfileScreen(
    viewModel: AuthViewModel? = null,
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onVerifyIdentityClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val userProfile = viewModel?.userProfile?.collectAsState()?.value

    LaunchedEffect(viewModel) {
        viewModel?.loadProfile()
        viewModel?.loadIdentityStatus()
    }

    val identityStatus = viewModel?.identityStatus?.collectAsState()?.value
    val isIdentityVerified = identityStatus?.first ?: (userProfile?.isIdentityVerified == true)
    val verificationStatus = identityStatus?.second ?: "unsubmitted"

    val navItems = listOf(
        BottomNavItem(
            route = "explorar",
            label = "Explorar",
            selectedIcon = painterResource(id = R.drawable.ic_compass)
        ),
        BottomNavItem(
            route = "traspasos",
            label = "Traspasos",
            selectedIcon = painterResource(id = R.drawable.ic_handshake)
        ),
        BottomNavItem(
            route = "publicar",
            label = "Publicar",
            selectedIcon = painterResource(id = R.drawable.ic_plus_circle)
        ),
        BottomNavItem(
            route = "perfil",
            label = "Perfil",
            selectedIcon = painterResource(id = R.drawable.ic_user_round)
        )
    )

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            AppNavigationBar(
                items = navItems,
                currentRoute = "perfil",
                onNavigate = onNavigateToRoute
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header Indicator
            ScreenHeaderIndicator(
                stepTitle = "01 / MI PERFIL",
                roleText = "Usuario"
            )

            // Headline Title & Subtitle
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

            // User Info Card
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
                    // Avatar Circle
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

                    // Verification Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(ExitColor)
                            .clickable {
                                if (isIdentityVerified || verificationStatus == "in_review") {
                                    onNavigateToRoute("identity_security")
                                } else {
                                    onVerifyIdentityClick()
                                }
                            }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_shield_check),
                                contentDescription = null,
                                tint = ActionGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = when {
                                    isIdentityVerified -> "Identidad verificada"
                                    verificationStatus == "in_review" -> "Identidad en revisión"
                                    else -> "Identidad pendiente · Verificar INE/Selfie"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ActionGreen
                            )
                        }
                    }
                }
            }

            // Reputation & Stats Grid Card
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
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${userProfile?.reputationScore?.let { "%.1f".format(it) } ?: "0.0"} ★",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = ActionGreen
                        )
                        Text(
                            text = "Reputación",
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${(userProfile?.activeHandoversCount ?: 0) + (userProfile?.certifiedHandoversCount ?: 0)}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Traspasos",
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${userProfile?.certifiedHandoversCount ?: 0}",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )
                        Text(
                            text = "Certificados",
                            fontSize = 11.sp,
                            color = SecondaryText
                        )
                    }
                }
            }

            // Options List
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {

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

                }
            }

            // Logout Button
            OutlinedButton(
                onClick = {
                    if (viewModel != null) {
                        viewModel.logout(onLogoutClick)
                    } else {
                        onLogoutClick()
                    }
                },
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

@Composable
private fun ProfileOptionItem(
    iconRes: Int,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 14.dp),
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
                    .size(36.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(ExitColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    tint = ActionGreen,
                    modifier = Modifier.size(18.dp)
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
                    text = subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }
        }

        Icon(
            painter = painterResource(id = R.drawable.ic_arrow_rigth),
            contentDescription = null,
            tint = SecondaryText,
            modifier = Modifier.size(14.dp)
        )
    }
}
