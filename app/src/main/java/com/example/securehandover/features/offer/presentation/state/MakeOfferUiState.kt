package com.example.securehandover.features.offer.presentation.state

import com.example.securehandover.features.offer.domain.model.OfferListingSummary
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard
import com.example.securehandover.features.offer.domain.model.SubmittedOffer

data class MakeOfferUiState(
    val isLoadingListing: Boolean = false,
    val listing: OfferListingSummary? = null,
    val offerAmountInput: String = "",
    val selectedPaymentMethod: String = "escrow", // "escrow" | "cash"
    val savedCards: List<SavedPaymentCard> = emptyList(),
    val selectedCard: SavedPaymentCard? = null,
    val showCardSheet: Boolean = false,
    val cardFormError: String? = null,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val submittedOffer: SubmittedOffer? = null
) {
    val isEscrow: Boolean
        get() = selectedPaymentMethod == "escrow"

    val isReadOnly: Boolean
        get() = submittedOffer != null || isSubmitting

    val parsedOfferAmount: Double
        get() = offerAmountInput.toDoubleOrNull() ?: 0.0

    val displayOfferAmount: Double
        get() = submittedOffer?.breakdown?.offerAmount ?: parsedOfferAmount

    val displayCertFeeMxn: Double
        get() = submittedOffer?.breakdown?.certifiedDeliveryFeeMxn ?: CERTIFIED_DELIVERY_FEE_MXN

    val displayCustodyFeeMxn: Double
        get() = submittedOffer?.breakdown?.let {
            (it.custodyFee - it.certifiedDeliveryFeeMxn).coerceAtLeast(0.0)
        } ?: if (isEscrow) parsedOfferAmount * CUSTODY_FEE_RATE else 0.0

    val displayTotalMxn: Double
        get() = submittedOffer?.breakdown?.totalAmount
            ?: (displayOfferAmount + displayCertFeeMxn + displayCustodyFeeMxn)

    companion object {
        private const val CERTIFIED_DELIVERY_FEE_MXN = 15.0
        private const val CUSTODY_FEE_RATE = 0.03
    }
}