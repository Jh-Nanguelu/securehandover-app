package com.example.securehandover.features.offer.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class OfferListingDto(
    val id: String = "",
    val title: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0,
    @SerialName("location_zone") val locationZone: String? = null,
    val status: String = "active",
    val images: List<OfferListingImageDto> = emptyList(),
    val seller: OfferSellerDto? = null
)

@Serializable
data class OfferListingImageDto(
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)

@Serializable
data class OfferSellerDto(
    @SerialName("visible_name") val visibleName: String = "Vendedor"
)

@Serializable
data class CreateOfferResponseDto(
    val id: String = "",
    val status: String = "pending",
    @SerialName("offer_amount") val offerAmount: Double = 0.0,
    @SerialName("custody_fee") val custodyFee: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0,
    @SerialName("fee_breakdown") val feeBreakdown: FeeBreakdownDto? = null
)

@Serializable
data class FeeBreakdownDto(
    @SerialName("offer_amount") val offerAmount: Double = 0.0,
    @SerialName("custody_percentage") val custodyPercentage: Double = 0.0,
    @SerialName("certified_delivery_fee_mxn") val certifiedDeliveryFeeMxn: Double = 0.0,
    @SerialName("custody_fee") val custodyFee: Double = 0.0,
    @SerialName("total_amount") val totalAmount: Double = 0.0
)

@Serializable
data class StoredCardDto(
    val id: String,
    val brand: String,
    val last4: String,
    val holderName: String,
    val expiryMonthYear: String,
    val isDebit: Boolean = true
)