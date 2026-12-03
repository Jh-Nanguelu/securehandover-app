package com.example.securehandover.features.handovers.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class HandoverListingDto(
    val id: String = "",
    val title: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0,
    @SerialName("location_zone") val locationZone: String? = null,
    val images: List<HandoverListingImageDto> = emptyList()
)

@Serializable
data class HandoverOfferSummaryDto(
    @SerialName("offer_amount") val offerAmount: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("payment_method") val paymentMethod: String = "escrow"
)

@Serializable
data class HandoverParticipantDto(
    val id: String = "",
    @SerialName("visible_name") val visibleName: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_identity_verified") val isIdentityVerified: Boolean = false
)

@Serializable
data class HandoverDto(
    val id: String = "",
    @SerialName("handover_code") val handoverCode: String = "",
    val role: String = "buyer",
    @SerialName("current_step") val currentStep: Int = 1,
    val status: String = "active",
    @SerialName("public_meeting_point") val publicMeetingPoint: MeetingPointDto? = null,
    @SerialName("buyer_gps_verified") val buyerGpsVerified: Boolean = false,
    @SerialName("seller_gps_verified") val sellerGpsVerified: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("completed_at") val completedAt: String? = null,
    val listing: HandoverListingDto? = null,
    val offer: HandoverOfferSummaryDto? = null,
    val buyer: HandoverParticipantDto? = null,
    val seller: HandoverParticipantDto? = null
)

@Serializable
data class MeetingPointDto(
    val name: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

@Serializable
data class OfferSummaryDto(
    val id: String = "",
    @SerialName("listing_id") val listingId: String = "",
    @SerialName("offer_amount") val offerAmount: Double = 0.0,
    @SerialName("custody_fee") val custodyFee: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("payment_method") val paymentMethod: String = "escrow",
    val status: String = "pending",
    val role: String = "buyer",
    @SerialName("created_at") val createdAt: String = "",
    val listing: HandoverListingDto? = null,
    val buyer: HandoverParticipantDto? = null,
    val seller: HandoverParticipantDto? = null
)

@Serializable
data class RawStepResponseDto(
    val raw: String
)

@Serializable
data class HandoverListingImageDto(
    val id: String = "",
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)