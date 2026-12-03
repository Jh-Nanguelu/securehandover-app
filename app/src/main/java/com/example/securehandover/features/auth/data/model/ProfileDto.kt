package com.example.securehandover.features.auth.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ProfileDto(
    val id: String = "",
    val email: String = "",
    @SerialName("full_name")
    val username: String = "",
    @SerialName("visible_name")
    val visibleName: String? = null,
    val phone: String? = null,
    @SerialName("location_zone")
    val locationZone: String? = null,
    @SerialName("avatar_url")
    val avatarUrl: String? = null,
    @SerialName("is_identity_verified")
    val isIdentityVerified: Boolean = false,
    @SerialName("kyc_status")
    val kycStatus: String = "unsubmitted",
    @SerialName("reputation_rating")
    val reputationScore: Double = 5.0,
    @SerialName("active_handovers_count")
    val activeHandoversCount: Int = 0,
    @SerialName("certified_handovers_count")
    val certifiedHandoversCount: Int = 0,
    @SerialName("profile_completed")
    val profileCompleted: Boolean = true
) {
    val displayName: String
        get() = visibleName?.takeIf { it.isNotBlank() }
            ?: username.takeIf { it.isNotBlank() }
            ?: email.substringBefore("@").ifBlank { "Usuario" }

    val displayLocation: String
        get() = locationZone?.takeIf { it.isNotBlank() } ?: "Roma Norte, CDMX"
}