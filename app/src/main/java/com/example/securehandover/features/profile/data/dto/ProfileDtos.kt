package com.example.securehandover.features.profile.data.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String = "",
    val email: String = "",
    @SerialName("visible_name") val visibleName: String? = null,
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    @SerialName("location_zone") val locationZone: String? = null,
    @SerialName("avatar_url") val avatarUrl: String? = null,
    @SerialName("is_identity_verified") val isIdentityVerified: Boolean = false,
    @SerialName("reputation_rating") val reputationRating: Double = 0.0,
    @SerialName("active_handovers_count") val activeHandoversCount: Int = 0,
    @SerialName("certified_handovers_count") val certifiedHandoversCount: Int = 0,
    @SerialName("reviews_count") val reviewsCount: Int = 0
)

@Serializable
data class IdentityStatusDto(
    @SerialName("is_identity_verified") val isIdentityVerified: Boolean = false,
    val status: String = "unsubmitted"
)

@Serializable
data class DigitalCertificateDto(
    val id: String = "",
    @SerialName("handover_id") val handoverId: String = "",
    @SerialName("certificate_code") val certificateCode: String = "",
    @SerialName("certificate_hash") val certificateHash: String = "",
    @SerialName("issued_at") val issuedAt: String = "",
    @SerialName("handover_code") val handoverCode: String? = null,
    val role: String = "",
    val listing: CertificateListingDto? = null
)

@Serializable
data class CertificateListingDto(
    val id: String = "",
    val title: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0
)

@Serializable
data class PaymentMethodDto(
    val id: String = "",
    val type: String = "",
    @SerialName("card_brand") val cardBrand: String = "",
    @SerialName("last_four") val lastFour: String = "",
    @SerialName("holder_name") val holderName: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class UserPreferencesDto(
    @SerialName("notifications_enabled") val notificationsEnabled: Boolean = true,
    @SerialName("public_location_approx") val publicLocationApprox: Boolean = true,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class FaqDto(
    val id: String = "",
    val category: String = "",
    val question: String = "",
    val answer: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)