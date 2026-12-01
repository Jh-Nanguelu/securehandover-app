package com.example.securehandover.features.handovers.domain.model

data class OfferItem(
    val id: String,
    val listingId: String,
    val listingTitle: String,
    val listingPriceMxn: Double,
    val locationZone: String?,
    val offerAmount: Double,
    val custodyFee: Double,
    val totalAmount: Double,
    val paymentMethod: String,
    val status: String,
    val role: String,
    val counterpartName: String,
    val counterpartVerified: Boolean,
    val createdAt: String
) {
    val isSeller: Boolean get() = role == "seller"
    val isPending: Boolean get() = status == "pending"
}