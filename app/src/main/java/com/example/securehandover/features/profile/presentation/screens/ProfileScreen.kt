package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.PrimaryText
import com.example.securehandover.core.ui.theme.SecondaryText
import com.example.securehandover.features.profile.presentation.components.*
import com.example.securehandover.features.profile.presentation.viewmodel.ProfileViewModel

@Composable
fun ProfileScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onVerifyIdentityClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val profile = uiState.profile

    LaunchedEffect(Unit) {
        viewModel.loadProfileOverview()
    }

    val isIdentityVerified = profile?.isIdentityVerified == true
    val verificationStatus = profile?.verificationStatus ?: "unsubmitted"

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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "13 / PERFIL",
                roleText = "Usuario"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "La confianza tiene\nnombre.",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 32.sp
                )
                Text(
                    text = "Administra tu identidad, tus artículos y la seguridad de tu cuenta.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProfileIdentityHeaderCard(
                displayName = profile?.displayName ?: "Usuario",
                locationZone = profile?.locationZone?.takeIf { it.isNotBlank() }
                    ?: profile?.email.orEmpty(),
                isIdentityVerified = isIdentityVerified,
                verificationStatus = verificationStatus,
                onStatusTagClick = {
                    if (isIdentityVerified || verificationStatus == "in_review") {
                        onNavigateToRoute("identity_security")
                    } else {
                        onVerifyIdentityClick()
                    }
                },
                onEditProfileClick = { onNavigateToRoute("edit_profile") }
            )

            ProfileReputationCard(
                reputationScore = profile?.reputationScore ?: 0.0,
                reviewsCount = profile?.reviewsCount ?: 0,
                activeHandoversCount = profile?.activeHandoversCount ?: 0,
                certifiedHandoversCount = profile?.certifiedHandoversCount ?: 0
            )

            ProfileMenuSectionCard(
                identitySubtitle = uiState.identitySubtitle,
                paymentSubtitle = uiState.defaultPaymentSubtitle,
                onNavigateToRoute = onNavigateToRoute
            )

            ProfileLogoutFooter(
                onLogoutClick = onLogoutClick
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}