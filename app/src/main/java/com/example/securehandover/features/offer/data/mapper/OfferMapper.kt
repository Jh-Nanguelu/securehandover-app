package com.example.securehandover.features.offer.data.mapper

import com.example.securehandover.features.offer.data.model.CreateOfferResponseDto
import com.example.securehandover.features.offer.data.model.OfferListingDto
import com.example.securehandover.features.offer.data.model.StoredCardDto
import com.example.securehandover.features.offer.domain.model.CardBrand
import com.example.securehandover.features.offer.domain.model.FeeBreakdown
import com.example.securehandover.features.offer.domain.model.OfferListingSummary
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard
import com.example.securehandover.features.offer.domain.model.SubmittedOffer

fun OfferListingDto.toDomain(): OfferListingSummary = OfferListingSummary(
    id = id,
    title = title,
    priceMxn = priceMxn,
    sellerName = seller?.visibleName?.ifBlank { "Vendedor" } ?: "Vendedor",
    locationZone = locationZone.orEmpty(),
    coverImageUrl = images.minByOrNull { it.orderIndex }?.imageUrl,
    status = status
)

fun CreateOfferResponseDto.toDomain(): SubmittedOffer {
    val bd = feeBreakdown
    return SubmittedOffer(
        id = id,
        status = status,
        breakdown = FeeBreakdown(
            offerAmount = bd?.offerAmount ?: offerAmount,
            custodyPercentage = bd?.custodyPercentage ?: 0.0,
            certifiedDeliveryFeeMxn = bd?.certifiedDeliveryFeeMxn ?: 0.0,
            custodyFee = bd?.custodyFee ?: custodyFee,
            totalAmount = bd?.totalAmount ?: totalAmount
        )
    )
}

fun StoredCardDto.toDomain(): SavedPaymentCard = SavedPaymentCard(
    id = id,
    brand = runCatching { CardBrand.valueOf(brand) }.getOrDefault(CardBrand.CARD),
    last4 = last4,
    holderName = holderName,
    expiryMonthYear = expiryMonthYear,
    isDebit = isDebit
)