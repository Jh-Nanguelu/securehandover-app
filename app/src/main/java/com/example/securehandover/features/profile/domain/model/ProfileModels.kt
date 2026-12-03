package com.example.securehandover.features.profile.domain.model

data class UserProfile(
    val id: String,
    val email: String,
    val displayName: String,
    val visibleName: String,
    val fullName: String,
    val phone: String,
    val locationZone: String,
    val avatarUrl: String?,
    val isIdentityVerified: Boolean,
    val verificationStatus: String,
    val reputationScore: Double,
    val activeHandoversCount: Int,
    val certifiedHandoversCount: Int,
    val reviewsCount: Int
)

data class DigitalCertificate(
    val id: String,
    val handoverId: String,
    val certificateCode: String,
    val certificateHash: String,
    val issuedAt: String,
    val handoverCode: String?,
    val role: String,
    val listing: CertificateListing?
)

data class CertificateListing(
    val id: String,
    val title: String,
    val priceMxn: Double
)

data class PaymentMethod(
    val id: String,
    val type: String,
    val cardBrand: String,
    val lastFour: String,
    val holderName: String?,
    val isDefault: Boolean
)

data class UserPreferences(
    val notificationsEnabled: Boolean,
    val publicLocationApprox: Boolean,
    val updatedAt: String?
)

data class FaqItem(
    val id: String,
    val category: String,
    val question: String,
    val answer: String,
    val orderIndex: Int
)