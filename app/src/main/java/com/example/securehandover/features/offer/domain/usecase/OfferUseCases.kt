package com.example.securehandover.features.offer.domain.usecase

import com.example.securehandover.features.offer.domain.model.OfferListingSummary
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard
import com.example.securehandover.features.offer.domain.model.SubmittedOffer
import com.example.securehandover.features.offer.domain.repository.OfferRepository
import javax.inject.Inject

class GetOfferListingUseCase @Inject constructor(
    private val repository: OfferRepository
) {
    suspend operator fun invoke(listingId: String): Result<OfferListingSummary> =
        repository.getListingSummary(listingId)
}

class GetSavedPaymentCardsUseCase @Inject constructor(
    private val repository: OfferRepository
) {
    suspend operator fun invoke(): List<SavedPaymentCard> =
        repository.getSavedCards()
}

class AddPaymentCardUseCase @Inject constructor(
    private val repository: OfferRepository
) {
    suspend operator fun invoke(
        cardNumber: String,
        holderName: String,
        expiryMonthYear: String,
        isDebit: Boolean
    ): Result<SavedPaymentCard> {
        val digits = cardNumber.filter { it.isDigit() }
        if (digits.length !in 15..16) {
            return Result.failure(IllegalArgumentException("Ingresa un número de tarjeta válido (15 o 16 dígitos)."))
        }
        if (holderName.trim().length < 3) {
            return Result.failure(IllegalArgumentException("Ingresa el nombre completo del titular."))
        }
        val cleanExpiry = expiryMonthYear.trim()
        val parts = cleanExpiry.split("/")
        val month = parts.getOrNull(0)?.toIntOrNull()
        val year = parts.getOrNull(1)?.toIntOrNull()
        if (month == null || month !in 1..12 || year == null || parts[1].length != 2) {
            return Result.failure(IllegalArgumentException("Vigencia inválida. Usa el formato MM/AA."))
        }
        return repository.addPaymentCard(digits, holderName.trim(), cleanExpiry, isDebit)
    }
}

class CreateOfferUseCase @Inject constructor(
    private val repository: OfferRepository
) {
    suspend operator fun invoke(
        listingId: String,
        offerAmount: Double,
        paymentMethod: String,
        selectedCard: SavedPaymentCard?
    ): Result<SubmittedOffer> {
        if (offerAmount <= 0.0) {
            return Result.failure(IllegalArgumentException("Ingresa un monto de oferta mayor a $0 MXN."))
        }
        if (paymentMethod == "escrow" && selectedCard == null) {
            return Result.failure(IllegalArgumentException("Agrega o selecciona una tarjeta para pago en custodia."))
        }
        return repository.createOffer(listingId, offerAmount, paymentMethod)
    }
}