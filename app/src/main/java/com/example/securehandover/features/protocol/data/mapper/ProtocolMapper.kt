package com.example.securehandover.features.protocol.data.mapper

import com.example.securehandover.features.protocol.data.dto.DigitalCertificateDto
import com.example.securehandover.features.protocol.data.dto.ProtocolHandoverDto
import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.HandoverReview
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import com.example.securehandover.features.protocol.domain.model.ProtocolMeetingPoint

fun ProtocolHandoverDto.toDomain(): ProtocolHandover {
    val fallbackZone = listing?.locationZone?.takeIf { it.isNotBlank() } ?: "Punto seguro acordado"
    val point = ProtocolMeetingPoint(
        name = publicMeetingPoint?.name?.takeIf { it.isNotBlank() } ?: fallbackZone,
        lat = publicMeetingPoint?.lat ?: 16.7516,
        lng = publicMeetingPoint?.lng ?: -93.1030,
        scheduledAt = publicMeetingPoint?.scheduledAt
    )
    val agreed = offer?.offerAmount?.takeIf { it > 0.0 } ?: listing?.priceMxn ?: 0.0

    return ProtocolHandover(
        id = id,
        handoverCode = handoverCode,
        role = role,
        currentStep = currentStep,
        status = status,
        meetingPoint = point,
        buyerGpsVerified = buyerGpsVerified,
        sellerGpsVerified = sellerGpsVerified,
        inspectionPassed = inspectionPassed,
        listingTitle = listing?.title?.ifBlank { "Artículo" } ?: "Artículo",
        listingImageUrl = listing?.images
            ?.sortedBy { it.orderIndex }
            ?.firstOrNull { it.imageUrl.isNotBlank() }
            ?.imageUrl,
        listingPriceMxn = listing?.priceMxn ?: 0.0,
        agreedAmountMxn = agreed,
        paymentMethod = offer?.paymentMethod ?: "escrow",
        buyerName = buyer?.visibleName?.ifBlank { "Comprador" } ?: "Comprador",
        buyerVerified = buyer?.isIdentityVerified ?: true,
        sellerName = seller?.visibleName?.ifBlank { "Vendedor" } ?: "Vendedor",
        sellerVerified = seller?.isIdentityVerified ?: true
    )
}

fun DigitalCertificateDto.toDomain(): DigitalCertificate = DigitalCertificate(
    id = id,
    handoverId = handoverId,
    certificateCode = certificateCode,
    certificateHash = certificateHash,
    signedPdfUrl = signedPdfUrl,
    issuedAt = issuedAt,
    viewerRole = viewerRole,
    myReview = myReview?.let {
        HandoverReview(
            id = it.id,
            rating = it.rating,
            comment = it.comment,
            role = it.role,
            createdAt = it.createdAt
        )
    },
    counterpartReview = counterpartReview?.let {
        HandoverReview(
            id = it.id,
            rating = it.rating,
            comment = it.comment,
            role = it.role,
            createdAt = it.createdAt
        )
    }
)