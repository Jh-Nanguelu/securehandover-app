package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.profile.presentation.viewmodel.ProfileViewModel

@Composable
fun DigitalCertificatesScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToHandoversClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val certificates by viewModel.certificates.collectAsState()
    val isLoading by viewModel.certificatesLoading.collectAsState()
    val error by viewModel.certificatesError.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadCertificates() }

    val navItems = listOf(
        BottomNavItem("explorar", "Explorar", painterResource(R.drawable.ic_compass)),
        BottomNavItem("traspasos", "Traspasos", painterResource(R.drawable.ic_handshake)),
        BottomNavItem("publicar", "Publicar", painterResource(R.drawable.ic_plus_circle)),
        BottomNavItem("perfil", "Perfil", painterResource(R.drawable.ic_user_round))
    )

    AppScaffold(showBackButton = true, onBackClick = onBackClick, bottomBar = {
        AppNavigationBar(navItems, "perfil", onNavigateToRoute)
    }) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Indicator
            ScreenHeaderIndicator(
                stepTitle = "PERFIL / DOCUMENTOS",
                showRoleBadge = false
            )

            // Title & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Mis actas digitales",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "El respaldo de tus traspasos completados.",
                    fontSize = 13.sp,
                    color = SecondaryText
                )
            }

            // Content based on state
            when {
                isLoading -> {
                    // Show loading indicator
                    CircularProgressIndicator(color = ActionGreen)
                }
                error != null -> {
                    // Show error message
                    Text(
                        text = error.orEmpty(),
                        color = RiskText,
                        fontSize = 13.sp
                    )
                }
                certificates.isEmpty() -> {
                    // Empty state card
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
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Aún no tienes actas",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = PrimaryText
                            )

                            Text(
                                text = "Una acta aparecerá después de completar un traspaso.",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }
                else -> {
                    // List of certificates
                    certificates.forEach { certificate ->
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
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = certificate.listing?.title ?: "Traspaso",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )

                                Text(
                                    text = "Código: ${certificate.certificateCode}",
                                    fontSize = 12.sp,
                                    color = SecondaryText
                                )

                                Text(
                                    text = "Hash: ${certificate.certificateHash.take(18)}…",
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )

                                Text(
                                    text = "Emitida: ${certificate.issuedAt}",
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                }
            }

            // Action Button
            AppButton(
                text = "Ver mis traspasos",
                onClick = onGoToHandoversClick,
                iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                containerColor = ActionGreen,
                contentColor = SurfaceColor,
                cornerRadius = 14.dp,
                height = 50.dp
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
