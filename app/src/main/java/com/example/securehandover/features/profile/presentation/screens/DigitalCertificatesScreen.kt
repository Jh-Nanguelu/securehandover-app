package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.alerts.ErrorAlert
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.profile.presentation.components.DigitalCertificateItemCard
import com.example.securehandover.features.profile.presentation.components.EmptyCertificatesCard
import com.example.securehandover.features.profile.presentation.viewmodel.ProfileViewModel

@Composable
fun DigitalCertificatesScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToHandoversClick: () -> Unit = {},
    onCertificateClick: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val certificates = uiState.certificates
    val isLoading = uiState.isLoading
    val error = uiState.errorMessage

    LaunchedEffect(Unit) {
        viewModel.loadCertificates()
    }

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "header") {
                ScreenHeaderIndicator(
                    stepTitle = "PERFIL / DOCUMENTOS",
                    showRoleBadge = false
                )
            }

            item(key = "title") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Mis actas digitales",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        lineHeight = 30.sp
                    )

                    Text(
                        text = "Toca cualquier acta para ver su detalle, calificaciones o descargarla en PDF.",
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                }
            }

            when {
                isLoading && certificates.isEmpty() -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ActionGreen)
                        }
                    }
                }

                error != null && certificates.isEmpty() -> {
                    item(key = "error") {
                        ErrorAlert(
                            title = "No se pudieron cargar las actas",
                            message = error,
                            iconPainter = painterResource(id = R.drawable.ic_flag)
                        )
                    }
                }

                certificates.isEmpty() -> {
                    item(key = "empty") {
                        EmptyCertificatesCard()
                    }
                }

                else -> {
                    items(
                        items = certificates,
                        key = { it.certificateCode }
                    ) { certificate ->
                        DigitalCertificateItemCard(
                            certificate = certificate,
                            onClick = {
                                if (certificate.handoverId.isNotBlank()) {
                                    onCertificateClick(certificate.handoverId)
                                }
                            }
                        )
                    }
                }
            }

            item(key = "action_button") {
                Column {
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
    }
}