package com.example.securehandover.features.handovers.domain.repository

import com.example.securehandover.features.handovers.domain.model.Handover
import com.example.securehandover.features.handovers.domain.model.OfferItem
import com.example.securehandover.features.handovers.domain.model.StepActionResult

interface HandoverRepository {
    suspend fun listHandovers(status: String? = null): List<Handover>
    suspend fun getHandoverById(id: String): Handover
    suspend fun listOffers(): List<OfferItem>
    suspend fun acceptOffer(offerId: String): String
    suspend fun rejectOffer(offerId: String)
    suspend fun stepGps(id: String, latitude: Double, longitude: Double): StepActionResult
    suspend fun stepInspection(id: String, passed: Boolean): StepActionResult
    suspend fun registerEvidence(id: String, photoBytes: List<ByteArray>): StepActionResult
    suspend fun freeze(id: String, reason: String, evidenceUrls: List<String> = emptyList())
    suspend fun completeWithVoice(id: String, audioBytes: ByteArray, durationSeconds: Double): StepActionResult
    suspend fun submitReview(id: String, rating: Int, comment: String? = null)
}