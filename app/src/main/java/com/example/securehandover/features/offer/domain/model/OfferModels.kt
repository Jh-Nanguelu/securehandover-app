package com.example.securehandover.features.offer.domain.model

data class OfferListingSummary(
    val id: String,
    val title: String,
    val priceMxn: Double,
    val sellerName: String,
    val locationZone: String,
    val coverImageUrl: String?,
    val status: String
)

enum class CardBrand(val displayName: String) {
    VISA("Visa"),
    MASTERCARD("Mastercard"),
    AMEX("American Express"),
    CARD("Tarjeta")
}

data class SavedPaymentCard(
    val id: String,
    val brand: CardBrand,
    val last4: String,
    val holderName: String,
    val expiryMonthYear: String,
    val isDebit: Boolean = true
)

data class FeeBreakdown(
    val offerAmount: Double,
    val custodyPercentage: Double,
    val certifiedDeliveryFeeMxn: Double,
    val custodyFee: Double,
    val totalAmount: Double
)

data class SubmittedOffer(
    val id: String,
    val status: String,
    val breakdown: FeeBreakdown
)