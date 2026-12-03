package com.example.securehandover.features.home.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ListingDto(
    val id: String = "",
    @SerialName("seller_id") val sellerId: String = "",
    val title: String = "",
    val category: String = "",
    val condition: String = "",
    val description: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0,
    @SerialName("location_zone") val locationZone: String? = null,
    val status: String = "active",
    @SerialName("image_urls") val imageUrls: List<String> = emptyList(),
    val images: List<ListingImageDto> = emptyList(),
    val questions: List<ListingQuestionDto> = emptyList(),
    @SerialName("created_at") val createdAt: String = "",
    val seller: SellerDto? = null
) {
    val resolvedImageUrls: List<String>
        get() = imageUrls.ifEmpty { images.sortedBy { it.orderIndex }.map { it.imageUrl } }
}

@Serializable
data class ListingImageDto(
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)

@Serializable
data class ListingQuestionDto(
    val id: String = "",
    val question: String = "",
    val answer: String? = null,
    @SerialName("created_at") val createdAt: String = "",
    val asker: ListingAskerDto? = null
)

@Serializable
data class ListingAskerDto(
    @SerialName("visible_name") val visibleName: String = "Usuario"
)

@Serializable
data class SellerDto(
    val id: String = "",
    @SerialName("visible_name") val visibleName: String = "",
    @SerialName("full_name") val fullName: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_identity_verified") val isIdentityVerified: Boolean = false,
    @SerialName("reputation_rating") val reputationRating: Double? = null,
    @SerialName("certified_handovers_count") val certifiedHandoversCount: Int = 0,
    @SerialName("location_zone") val locationZone: String? = null
)
