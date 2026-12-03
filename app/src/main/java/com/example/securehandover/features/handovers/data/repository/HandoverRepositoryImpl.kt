package com.example.securehandover.features.handovers.data.repository

import com.example.securehandover.features.handovers.data.datasource.HandoverRemoteDataSource
import com.example.securehandover.features.handovers.data.mapper.toDomain
import com.example.securehandover.features.handovers.domain.model.Handover
import com.example.securehandover.features.handovers.domain.model.OfferItem
import com.example.securehandover.features.handovers.domain.model.StepActionResult
import com.example.securehandover.features.handovers.domain.repository.HandoverRepository
import javax.inject.Inject

class HandoverRepositoryImpl @Inject constructor(
    private val remoteDataSource: HandoverRemoteDataSource
) : HandoverRepository {

    override suspend fun listHandovers(status: String?): List<Handover> =
        remoteDataSource.list(status).map { it.toDomain() }

    override suspend fun getHandoverById(id: String): Handover =
        remoteDataSource.getById(id).toDomain()

    override suspend fun listOffers(): List<OfferItem> =
        remoteDataSource.listOffers().map { it.toDomain() }

    override suspend fun acceptOffer(offerId: String): String =
        remoteDataSource.acceptOffer(offerId)

    override suspend fun rejectOffer(offerId: String) =
        remoteDataSource.rejectOffer(offerId)

    override suspend fun stepGps(id: String, latitude: Double, longitude: Double): StepActionResult =
        remoteDataSource.stepGps(id, latitude, longitude).toDomain()

    override suspend fun stepInspection(id: String, passed: Boolean): StepActionResult =
        remoteDataSource.stepInspection(id, passed).toDomain()

    override suspend fun registerEvidence(id: String, photoBytes: List<ByteArray>): StepActionResult {
        val paths = photoBytes.map { remoteDataSource.uploadEvidencePhoto(id, it) }
        return remoteDataSource.stepEvidence(id, paths).toDomain()
    }

    override suspend fun freeze(id: String, reason: String, evidenceUrls: List<String>) =
        remoteDataSource.freeze(id, reason, evidenceUrls)

    override suspend fun completeWithVoice(id: String, audioBytes: ByteArray, durationSeconds: Double): StepActionResult =
        remoteDataSource.completeWithVoice(id, audioBytes, durationSeconds).toDomain()

    override suspend fun submitReview(id: String, rating: Int, comment: String?) =
        remoteDataSource.submitReview(id, rating, comment)
}