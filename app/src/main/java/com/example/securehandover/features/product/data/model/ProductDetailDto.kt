package com.example.securehandover.features.product.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProductDetailDto(
    val id: String = "",
    @SerialName("seller_id") val sellerId: String = "",
    val title: String = "",
    val category: String = "",
    val condition: String = "",
    val description: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0,
    @SerialName("location_zone") val locationZone: String? = null,
    val status: String = "active",
    val images: List<ProductImageDto> = emptyList(),
    val seller: ProductSellerDto? = null,
    val questions: List<ProductQuestionDto> = emptyList()
)

@Serializable
data class ProductImageDto(
    @SerialName("image_url") val imageUrl: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)

@Serializable
data class ProductSellerDto(
    val id: String = "",
    @SerialName("visible_name") val visibleName: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_identity_verified") val isIdentityVerified: Boolean = false,
    @SerialName("reputation_rating") val reputationRating: Double? = null,
    @SerialName("certified_handovers_count") val certifiedHandoversCount: Int = 0,
    @SerialName("location_zone") val locationZone: String? = null
)

@Serializable
data class ProductQuestionDto(
    val id: String = "",
    val question: String = "",
    val answer: String? = null,
    val asker: ProductAskerDto? = null
)

@Serializable
data class ProductAskerDto(
    @SerialName("visible_name") val visibleName: String = "Usuario"
)