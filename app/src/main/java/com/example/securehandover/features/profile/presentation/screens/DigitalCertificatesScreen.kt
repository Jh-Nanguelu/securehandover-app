package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.profile.presentation.viewmodel.ProfileViewModel

@Composable
fun DigitalCertificatesScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onGoToHandoversClick: () -> Unit = {}
) {
    val certificates by viewModel.certificates.collectAsState()
    val isLoading by viewModel.certificatesLoading.collectAsState()
    val error by viewModel.certificatesError.collectAsState()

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
                        text = "El respaldo de tus traspasos completados.",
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

                error != null -> {
                    item(key = "error") {
                        ErrorAlert(
                            title = "No se pudieron cargar las actas",
                            message = error.orEmpty(),
                            iconPainter = painterResource(id = R.drawable.ic_flag)
                        )
                    }
                }

                certificates.isEmpty() -> {
                    item(key = "empty") {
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
                                    text = "Un acta aparecerá después de completar un traspaso.",
                                    fontSize = 12.sp,
                                    color = SecondaryText
                                )
                            }
                        }
                    }
                }

                else -> {
                    items(
                        items = certificates,
                        key = { it.certificateCode }
                    ) { certificate ->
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
                                verticalArrangement = Arrangement.spacedBy(8.dp)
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
                                        text = certificate.issuedAt,
                                        fontSize = 11.sp,
                                        color = SecondaryText
                                    )
                                }

                                Text(
                                    text = certificate.listing?.title ?: "Traspaso",
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )

                                Text(
                                    text = "Hash: ${certificate.certificateHash.take(18)}…",
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                            }
                        }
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