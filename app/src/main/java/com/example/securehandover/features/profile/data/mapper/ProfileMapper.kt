package com.example.securehandover.features.profile.data.mapper

import com.example.securehandover.features.profile.data.dto.*
import com.example.securehandover.features.profile.domain.model.*

fun ProfileDto.toDomain(identityStatus: IdentityStatusDto? = null): UserProfile {
    val resolvedName = visibleName?.takeIf { it.isNotBlank() }
        ?: fullName?.takeIf { it.isNotBlank() }
        ?: email.substringBefore("@").ifBlank { "Usuario" }

    val verified = isIdentityVerified ||
            (identityStatus?.isIdentityVerified == true) ||
            identityStatus?.status.equals("verified", ignoreCase = true) ||
            identityStatus?.status.equals("approved", ignoreCase = true)

    val resolvedStatus = when {
        verified -> "verified"
        !identityStatus?.status.isNullOrBlank() -> identityStatus.status
        else -> "unsubmitted"
    }

    return UserProfile(
        id = id,
        email = email,
        displayName = resolvedName,
        visibleName = visibleName.orEmpty(),
        fullName = fullName.orEmpty(),
        phone = phone.orEmpty(),
        locationZone = locationZone.orEmpty(),
        avatarUrl = avatarUrl,
        isIdentityVerified = verified,
        verificationStatus = resolvedStatus,
        reputationScore = reputationRating,
        activeHandoversCount = activeHandoversCount,
        certifiedHandoversCount = certifiedHandoversCount,
        reviewsCount = reviewsCount
    )
}

fun DigitalCertificateDto.toDomain(): DigitalCertificate = DigitalCertificate(
    id = id,
    handoverId = handoverId,
    certificateCode = certificateCode,
    certificateHash = certificateHash,
    issuedAt = issuedAt,
    handoverCode = handoverCode,
    role = role,
    listing = listing?.let {
        CertificateListing(
            id = it.id,
            title = it.title,
            priceMxn = it.priceMxn
        )
    }
)

fun PaymentMethodDto.toDomain(): PaymentMethod = PaymentMethod(
    id = id,
    type = type,
    cardBrand = cardBrand,
    lastFour = lastFour,
    holderName = holderName,
    isDefault = isDefault
)

fun UserPreferencesDto.toDomain(): UserPreferences = UserPreferences(
    notificationsEnabled = notificationsEnabled,
    publicLocationApprox = publicLocationApprox,
    updatedAt = updatedAt
)

fun FaqDto.toDomain(): FaqItem = FaqItem(
    id = id,
    category = category,
    question = question,
    answer = answer,
    orderIndex = orderIndex
)