package com.example.securehandover.features.offer.domain.repository

import com.example.securehandover.features.offer.domain.model.OfferListingSummary
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard
import com.example.securehandover.features.offer.domain.model.SubmittedOffer

interface OfferRepository {
    suspend fun getListingSummary(listingId: String): Result<OfferListingSummary>
    suspend fun getSavedCards(): List<SavedPaymentCard>
    suspend fun addPaymentCard(
        cardNumber: String,
        holderName: String,
        expiryMonthYear: String,
        isDebit: Boolean
    ): Result<SavedPaymentCard>
    suspend fun createOffer(
        listingId: String,
        offerAmount: Double,
        paymentMethod: String
    ): Result<SubmittedOffer>
}