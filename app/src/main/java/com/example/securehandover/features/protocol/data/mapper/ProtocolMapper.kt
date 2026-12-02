package com.example.securehandover.features.protocol.data.mapper

import com.example.securehandover.features.protocol.data.dto.DigitalCertificateDto
import com.example.securehandover.features.protocol.data.dto.ProtocolHandoverDto
import com.example.securehandover.features.protocol.data.pdf.CertificatePdfPayload
import com.example.securehandover.features.protocol.data.pdf.EvidencePhotoEntry
import com.example.securehandover.features.protocol.domain.model.CertificateEvidencePhoto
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

fun DigitalCertificateDto.toDomain(): DigitalCertificate {
    val summary = summaryData
    val meetingPoint = summary?.meetingPoint
    val sortedProductImages = summary?.listing?.images
        ?.sortedBy { it.orderIndex }
        ?.map { it.imageUrl }
        ?.filter { it.isNotBlank() }
        .orEmpty()

    val resolvedAmount = summary?.offer?.totalAmount?.takeIf { it > 0.0 }
        ?: summary?.offer?.offerAmount?.takeIf { it > 0.0 }
        ?: summary?.listing?.priceMxn
        ?: 0.0

    return DigitalCertificate(
        id = id,
        handoverId = handoverId,
        certificateCode = certificateCode,
        certificateHash = certificateHash,
        signedPdfUrl = signedPdfUrl,
        issuedAt = issuedAt,
        viewerRole = viewerRole,
        listingTitle = summary?.listing?.title ?: "Artículo certificado",
        agreedAmount = resolvedAmount,
        locationZone = summary?.listing?.locationZone.orEmpty(),
        meetingPlaceName = meetingPoint?.name.orEmpty(),
        meetingLat = meetingPoint?.lat?.takeIf { it != 0.0 },
        meetingLng = meetingPoint?.lng?.takeIf { it != 0.0 },
        sellerName = summary?.seller?.visibleName?.ifBlank { "Vendedor verificado" } ?: "Vendedor verificado",
        buyerName = summary?.buyer?.visibleName?.ifBlank { "Comprador verificado" } ?: "Comprador verificado",
        productImageUrls = sortedProductImages,
        evidencePhotos = evidencePhotos
            .filter { it.url.isNotBlank() }
            .map {
                CertificateEvidencePhoto(
                    id = it.id,
                    url = it.url,
                    role = it.role,
                    capturedAt = it.capturedAt
                )
            },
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
}

fun DigitalCertificate.toPdfPayload(): CertificatePdfPayload {
    val evidenceEntries = evidencePhotos.mapIndexed { index, photo ->
        val actor = if (photo.role.equals("seller", ignoreCase = true)) "Vendedor" else "Comprador"
        EvidencePhotoEntry(
            label = "Evidencia #${index + 1} ($actor)",
            capturedAt = photo.capturedAt.take(19).replace("T", " "),
            url = photo.url
        )
    }

    return CertificatePdfPayload(
        certificateCode = certificateCode,
        certificateHash = certificateHash,
        issuedAt = issuedAt.take(19).replace("T", " "),
        listingTitle = listingTitle,
        priceMxn = agreedAmount,
        sellerName = sellerName,
        buyerName = buyerName,
        placeName = meetingPlaceName,
        address = locationZone,
        latitude = meetingLat,
        longitude = meetingLng,
        productPhotoUrls = productImageUrls,
        buyerEvidencePhotos = evidenceEntries
    )
}