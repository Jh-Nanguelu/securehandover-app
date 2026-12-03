package com.example.securehandover.features.handovers.data.mapper

import com.example.securehandover.features.handovers.data.remote.dto.HandoverDto
import com.example.securehandover.features.handovers.data.remote.dto.HandoverListingDto
import com.example.securehandover.features.handovers.data.remote.dto.HandoverOfferSummaryDto
import com.example.securehandover.features.handovers.data.remote.dto.HandoverParticipantDto
import com.example.securehandover.features.handovers.data.remote.dto.MeetingPointDto
import com.example.securehandover.features.handovers.data.remote.dto.OfferSummaryDto
import com.example.securehandover.features.handovers.data.remote.dto.RawStepResponseDto
import com.example.securehandover.features.handovers.domain.model.Handover
import com.example.securehandover.features.handovers.domain.model.HandoverListing
import com.example.securehandover.features.handovers.domain.model.HandoverOfferSummary
import com.example.securehandover.features.handovers.domain.model.HandoverParticipant
import com.example.securehandover.features.handovers.domain.model.MeetingPoint
import com.example.securehandover.features.handovers.domain.model.OfferItem
import com.example.securehandover.features.handovers.domain.model.StepActionResult

fun HandoverDto.toDomain(): Handover = Handover(
    id = id,
    handoverCode = handoverCode,
    role = role,
    currentStep = currentStep,
    status = status,
    publicMeetingPoint = publicMeetingPoint?.toDomain(),
    buyerGpsVerified = buyerGpsVerified,
    sellerGpsVerified = sellerGpsVerified,
    createdAt = createdAt,
    completedAt = completedAt,
    listing = listing?.toDomain(),
    offer = offer?.toDomain(),
    buyer = buyer?.toDomain(),
    seller = seller?.toDomain()
)

fun HandoverListingDto.toDomain(): HandoverListing = HandoverListing(
    id = id,
    title = title,
    priceMxn = priceMxn,
    locationZone = locationZone,
    coverImageUrl = images
        .sortedBy { it.orderIndex }
        .firstOrNull { it.imageUrl.isNotBlank() }
        ?.imageUrl
)

fun HandoverOfferSummaryDto.toDomain(): HandoverOfferSummary = HandoverOfferSummary(
    offerAmount = offerAmount,
    totalAmount = totalAmount,
    paymentMethod = paymentMethod
)

fun HandoverParticipantDto.toDomain(): HandoverParticipant = HandoverParticipant(
    id = id,
    visibleName = visibleName,
    avatarUrl = avatarUrl,
    isIdentityVerified = isIdentityVerified
)

fun MeetingPointDto.toDomain(): MeetingPoint = MeetingPoint(
    name = name,
    lat = lat,
    lng = lng
)

fun OfferSummaryDto.toDomain(): OfferItem {
    val counterpart = if (role == "seller") buyer else seller
    return OfferItem(
        id = id,
        listingId = listingId,
        listingTitle = listing?.title ?: "Publicación",
        listingPriceMxn = listing?.priceMxn ?: 0.0,
        locationZone = listing?.locationZone,
        offerAmount = offerAmount,
        custodyFee = custodyFee,
        totalAmount = totalAmount,
        paymentMethod = paymentMethod,
        status = status,
        role = role,
        counterpartName = counterpart?.visibleName?.ifBlank { "Usuario" } ?: "Usuario",
        counterpartVerified = counterpart?.isIdentityVerified ?: false,
        createdAt = createdAt
    )
}

fun RawStepResponseDto.toDomain(): StepActionResult = StepActionResult(raw = raw)