package com.example.securehandover.features.handovers.domain.model

data class Handover(
    val id: String,
    val handoverCode: String,
    val role: String,
    val currentStep: Int,
    val status: String,
    val publicMeetingPoint: MeetingPoint?,
    val buyerGpsVerified: Boolean,
    val sellerGpsVerified: Boolean,
    val createdAt: String,
    val completedAt: String?,
    val listing: HandoverListing?,
    val offer: HandoverOfferSummary?,
    val buyer: HandoverParticipant?,
    val seller: HandoverParticipant?
) {
    val isSeller: Boolean get() = role == "seller"
}

data class HandoverListing(
    val id: String,
    val title: String,
    val priceMxn: Double,
    val locationZone: String?,
    val coverImageUrl: String?
)

data class HandoverOfferSummary(
    val offerAmount: Double,
    val totalAmount: Double,
    val paymentMethod: String
)

data class HandoverParticipant(
    val id: String,
    val visibleName: String,
    val avatarUrl: String?,
    val isIdentityVerified: Boolean
)

data class MeetingPoint(
    val name: String,
    val lat: Double,
    val lng: Double
)

data class StepActionResult(
    val raw: String
)