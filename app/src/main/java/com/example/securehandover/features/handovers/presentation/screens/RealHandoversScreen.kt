package com.example.securehandover.features.handovers.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.handovers.presentation.components.HandoverSummaryCard
import com.example.securehandover.features.handovers.presentation.components.PendingOfferCard
import com.example.securehandover.features.handovers.presentation.components.ProtocolGuideSection
import com.example.securehandover.features.handovers.presentation.state.HandoverTab
import com.example.securehandover.features.handovers.presentation.viewmodel.HandoverViewModel
import com.example.securehandover.features.home.presentation.components.CategoryChip
import java.text.NumberFormat
import java.util.Locale

@Composable
fun RealHandoversScreen(
    viewModel: HandoverViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueProtocolClick: (handoverId: String, currentStep: Int, status: String) -> Unit = { _, _, _ -> }
) {
    val uiState by viewModel.uiState.collectAsState()
    val currencyFormatter = remember {
        NumberFormat.getCurrencyInstance(Locale.US).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
    }
    val formatMxn: (Double) -> String = remember(currencyFormatter) {
        { amount -> "${currencyFormatter.format(amount)} MXN" }
    }

    LaunchedEffect(Unit) {
        viewModel.loadHandovers()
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
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            item(key = "header_indicator") {
                ScreenHeaderIndicator(
                    stepTitle = "11 / TRASPASOS",
                    roleText = "Comprador / Vendedor"
                )
            }

            item(key = "headline") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Cada trato, bajo control.",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        lineHeight = 30.sp
                    )
                    Text(
                        text = "Responde ofertas pendientes y continúa cada entrega desde donde la dejaste.",
                        fontSize = 13.sp,
                        color = SecondaryText,
                        lineHeight = 18.sp
                    )
                }
            }

            item(key = "filter_tabs") {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item(key = "tab_active") {
                        CategoryChip(
                            text = "Activos (${uiState.activeHandovers.size})",
                            isSelected = uiState.selectedTab == HandoverTab.ACTIVE,
                            onClick = { viewModel.selectTab(HandoverTab.ACTIVE) }
                        )
                    }
                    item(key = "tab_offers") {
                        CategoryChip(
                            text = "Ofertas (${uiState.pendingOffers.size})",
                            isSelected = uiState.selectedTab == HandoverTab.OFFERS,
                            onClick = { viewModel.selectTab(HandoverTab.OFFERS) }
                        )
                    }
                    item(key = "tab_completed") {
                        CategoryChip(
                            text = "Finalizados (${uiState.completedHandovers.size})",
                            isSelected = uiState.selectedTab == HandoverTab.COMPLETED,
                            onClick = { viewModel.selectTab(HandoverTab.COMPLETED) }
                        )
                    }
                }
            }

            if (uiState.isLoading && uiState.handovers.isEmpty() && uiState.offers.isEmpty()) {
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

            if (uiState.errorMessage != null) {
                item(key = "error") {
                    ErrorAlert(
                        title = "No se pudieron cargar",
                        message = uiState.errorMessage.orEmpty(),
                        iconPainter = painterResource(R.drawable.ic_flag)
                    )
                }
            }

            when (uiState.selectedTab) {
                HandoverTab.OFFERS -> {
                    val offers = uiState.pendingOffers
                    if (!uiState.isLoading && offers.isEmpty()) {
                        item(key = "empty_offers") {
                            EmptySectionCard("No tienes ofertas pendientes en este momento.")
                        }
                    } else {
                        items(items = offers, key = { it.id }) { offer ->
                            PendingOfferCard(
                                offer = offer,
                                isProcessing = uiState.processingOfferId == offer.id,
                                formatMxn = formatMxn,
                                onAcceptClick = {
                                    viewModel.acceptOffer(offer.id) { handoverId ->
                                        onContinueProtocolClick(handoverId, 1, "active")
                                    }
                                },
                                onRejectClick = { viewModel.rejectOffer(offer.id) }
                            )
                        }
                    }
                }

                HandoverTab.ACTIVE -> {
                    val active = uiState.activeHandovers
                    if (!uiState.isLoading && active.isEmpty()) {
                        item(key = "empty_active") {
                            EmptySectionCard("No tienes traspasos activos. Cuando una oferta sea aceptada aparecerá aquí.")
                        }
                    } else {
                        items(items = active, key = { it.id }) { handover ->
                            HandoverSummaryCard(
                                handover = handover,
                                isCompleted = false,
                                formatMxn = formatMxn,
                                onContinueClick = {
                                    onContinueProtocolClick(
                                        handover.id,
                                        handover.currentStep,
                                        handover.status
                                    )
                                }
                            )
                        }
                    }
                }

                HandoverTab.COMPLETED -> {
                    val completed = uiState.completedHandovers
                    if (!uiState.isLoading && completed.isEmpty()) {
                        item(key = "empty_completed") {
                            EmptySectionCard("Aún no tienes traspasos finalizados.")
                        }
                    } else {
                        items(items = completed, key = { it.id }) { handover ->
                            HandoverSummaryCard(
                                handover = handover,
                                isCompleted = true,
                                formatMxn = formatMxn,
                                onContinueClick = {}
                            )
                        }
                    }
                }
            }

            item(key = "protocol_guide") {
                ProtocolGuideSection(
                    hasCompletedHandovers = uiState.completedHandovers.isNotEmpty()
                )
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun EmptySectionCard(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor)
    ) {
        Text(
            text = message,
            modifier = Modifier.padding(16.dp),
            fontSize = 13.sp,
            color = SecondaryText
        )
    }
}