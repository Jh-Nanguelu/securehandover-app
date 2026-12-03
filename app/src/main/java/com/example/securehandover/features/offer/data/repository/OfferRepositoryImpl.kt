package com.example.securehandover.features.offer.data.repository

import com.example.securehandover.features.offer.data.datasource.OfferRemoteDataSource
import com.example.securehandover.features.offer.data.datasource.PaymentCardLocalDataSource
import com.example.securehandover.features.offer.data.mapper.toDomain
import com.example.securehandover.features.offer.domain.model.OfferListingSummary
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard
import com.example.securehandover.features.offer.domain.model.SubmittedOffer
import com.example.securehandover.features.offer.domain.repository.OfferRepository
import javax.inject.Inject

class OfferRepositoryImpl @Inject constructor(
    private val remoteDataSource: OfferRemoteDataSource,
    private val cardLocalDataSource: PaymentCardLocalDataSource
) : OfferRepository {

    override suspend fun getListingSummary(listingId: String): Result<OfferListingSummary> =
        runCatching { remoteDataSource.getListingSummary(listingId).toDomain() }

    override suspend fun getSavedCards(): List<SavedPaymentCard> =
        cardLocalDataSource.getCards().map { it.toDomain() }

    override suspend fun addPaymentCard(
        cardNumber: String,
        holderName: String,
        expiryMonthYear: String,
        isDebit: Boolean
    ): Result<SavedPaymentCard> = runCatching {
        cardLocalDataSource.addCard(cardNumber, holderName, expiryMonthYear, isDebit).toDomain()
    }

    override suspend fun createOffer(
        listingId: String,
        offerAmount: Double,
        paymentMethod: String
    ): Result<SubmittedOffer> = runCatching {
        remoteDataSource.createOffer(listingId, offerAmount, paymentMethod).toDomain()
    }
}