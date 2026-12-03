package com.example.securehandover.features.offer.presentation.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import com.example.securehandover.R
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.PrimaryText
import com.example.securehandover.core.ui.theme.RiskText
import com.example.securehandover.features.offer.presentation.components.*
import com.example.securehandover.features.offer.presentation.viewmodel.OfferViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun MakeOfferScreen(
    listingId: String,
    viewModel: OfferViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onReviewOfferClick: () -> Unit = {}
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

    LaunchedEffect(listingId) {
        viewModel.initialize(listingId)
    }

    if (uiState.showCardSheet) {
        PaymentCardBottomSheet(
            savedCards = uiState.savedCards,
            selectedCard = uiState.selectedCard,
            cardFormError = uiState.cardFormError,
            onSelectCard = viewModel::selectCard,
            onAddCard = viewModel::addNewCard,
            onDismiss = viewModel::closeCardSheet
        )
    }

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            GlobalBottomActionBar(
                infoText = when {
                    uiState.submittedOffer != null -> "Oferta enviada al vendedor. Revisa su estado en Traspasos."
                    uiState.errorMessage != null -> uiState.errorMessage.orEmpty()
                    else -> "Monto total estimado: ${formatMxn(uiState.displayTotalMxn)}"
                },
                buttonText = when {
                    uiState.isSubmitting -> "Enviando oferta…"
                    uiState.submittedOffer != null -> "Ir a traspasos"
                    else -> "Enviar oferta"
                },
                onButtonClick = {
                    if (uiState.submittedOffer != null) {
                        onReviewOfferClick()
                    } else if (!uiState.isSubmitting) {
                        viewModel.submitOffer(listingId)
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "05 / HACER OFERTA",
                roleText = "Comprador"
            )

            Text(
                text = "Acuerda el precio. Protege el pago.",
                fontSize = 26.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText,
                lineHeight = 30.sp
            )

            OfferListingCard(
                listing = uiState.listing,
                isLoading = uiState.isLoadingListing,
                formatMxn = formatMxn
            )

            VerifiedIdentityBadge()

            OfferAmountCard(
                amountInput = uiState.offerAmountInput,
                listing = uiState.listing,
                enabled = !uiState.isReadOnly,
                formatMxn = formatMxn,
                onAmountChanged = viewModel::onOfferAmountChanged
            )

            Text(
                text = "¿Cómo quieres pagar?",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )

            PaymentMethodOption(
                title = "Pago digital en custodia",
                description = "Se resguarda al enviar tu oferta y solo se libera al completar el protocolo de entrega.",
                iconRes = R.drawable.ic_shield_check,
                selected = uiState.isEscrow,
                enabled = !uiState.isReadOnly,
                onClick = { viewModel.onPaymentMethodSelected("escrow") }
            )

            PaymentMethodOption(
                title = "Efectivo presencial",
                description = "Pago en persona, sin custodia. Certificado digital respaldado por GPS, biometría y fotos.",
                iconRes = R.drawable.ic_id_card,
                selected = !uiState.isEscrow,
                enabled = !uiState.isReadOnly,
                onClick = { viewModel.onPaymentMethodSelected("cash") }
            )

            AnimatedVisibility(
                visible = uiState.isEscrow,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                SelectedCardBanner(
                    card = uiState.selectedCard,
                    enabled = !uiState.isReadOnly,
                    onClick = viewModel::openCardSheet
                )
            }

            CostBreakdownCard(
                offerAmount = uiState.displayOfferAmount,
                certFee = uiState.displayCertFeeMxn,
                custodyFee = uiState.displayCustodyFeeMxn,
                totalAmount = uiState.displayTotalMxn,
                showCustodyFee = uiState.isEscrow,
                formatMxn = formatMxn
            )

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage.orEmpty(),
                    color = RiskText,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}