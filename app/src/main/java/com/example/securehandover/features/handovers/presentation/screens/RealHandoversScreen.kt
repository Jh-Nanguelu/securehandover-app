package com.example.securehandover.features.handovers.presentation.screens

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
import com.example.securehandover.features.handovers.presentation.viewmodel.HandoverViewModel
import com.example.securehandover.features.home.presentation.components.CategoryChip

private fun mapHandoverStatusLabel(status: String): String = when (status.lowercase()) {
    "scheduled", "pending_meeting" -> "Cita programada"
    "gps_verified" -> "Paso 1/4 · GPS verificado"
    "qr_verified" -> "Paso 2/4 · QR validado"
    "evidence_uploaded" -> "Paso 3/4 · Evidencia subida"
    "voice_signed" -> "Paso 4/4 · Voz firmada"
    "completed" -> "Entrega certificada"
    "disputed_frozen" -> "En revisión / congelado"
    "cancelled" -> "Cancelado"
    else -> status.replaceFirstChar { it.uppercase() }
}

@Composable
fun RealHandoversScreen(
    viewModel: HandoverViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueProtocolClick: (String) -> Unit = {}
) {
    val handovers by viewModel.handovers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var showCompleted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadHandovers()
    }

    val visibleHandovers = remember(handovers, showCompleted) {
        handovers.filter {
            if (showCompleted) {
                it.status == "completed"
            } else {
                it.status != "completed" && it.status != "disputed_frozen" && it.status != "cancelled"
            }
        }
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item(key = "header_indicator") {
                ScreenHeaderIndicator(
                    stepTitle = "11 / TRASPASOS",
                    roleText = "Comprador"
                )
            }

            item(key = "headline") {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Cada trato, bajo control.",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        lineHeight = 30.sp
                    )
                    Text(
                        text = "Consulta tus acuerdos y continúa cada entrega desde donde la dejaste.",
                        fontSize = 13.sp,
                        color = SecondaryText,
                        lineHeight = 18.sp
                    )
                }
            }

            item(key = "filter_tabs") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CategoryChip(
                        text = "Activos",
                        isSelected = !showCompleted,
                        onClick = { showCompleted = false }
                    )
                    CategoryChip(
                        text = "Finalizados",
                        isSelected = showCompleted,
                        onClick = { showCompleted = true }
                    )
                }
            }

            if (isLoading && visibleHandovers.isEmpty()) {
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

            if (error != null) {
                item(key = "error") {
                    ErrorAlert(
                        title = "No se pudieron cargar",
                        message = error.orEmpty(),
                        iconPainter = painterResource(R.drawable.ic_flag)
                    )
                }
            }

            if (!isLoading && visibleHandovers.isEmpty()) {
                item(key = "empty") {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = BorderStroke(1.dp, BorderColor)
                    ) {
                        Text(
                            text = "No tienes traspasos en esta sección.",
                            modifier = Modifier.padding(16.dp),
                            fontSize = 13.sp,
                            color = SecondaryText
                        )
                    }
                }
            }

            items(
                items = visibleHandovers,
                key = { it.id }
            ) { handover ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    border = BorderStroke(1.dp, BorderColor)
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
                            Text(
                                text = "Código ${handover.handoverCode}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = ActionGreen
                            )

                            AppStatusTag(
                                text = mapHandoverStatusLabel(handover.status),
                                containerColor = if (showCompleted) ExitColor else Resume,
                                contentColor = if (showCompleted) ActionGreen else SecondaryText
                            )
                        }

                        Text(
                            text = handover.listing?.title ?: "Traspaso",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )

                        handover.publicMeetingPoint?.let { point ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_map_pin),
                                    contentDescription = null,
                                    tint = ActionGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = point.name,
                                    fontSize = 12.sp,
                                    color = SecondaryText
                                )
                            }
                        }

                        if (!showCompleted) {
                            Spacer(modifier = Modifier.height(2.dp))
                            AppButton(
                                text = "Continuar protocolo",
                                onClick = { onContinueProtocolClick(handover.id) },
                                iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                                containerColor = ActionGreen,
                                contentColor = SurfaceColor,
                                cornerRadius = 12.dp
                            )
                        }
                    }
                }
            }
        }
    }
}