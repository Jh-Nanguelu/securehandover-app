package com.example.securehandover.features.protocol.domain.repository

import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover

interface ProtocolRepository {
    suspend fun getHandover(handoverId: String): ProtocolHandover
    suspend fun updateMeetingPoint(
        handoverId: String,
        name: String,
        lat: Double,
        lng: Double,
        scheduledAt: String?
    )
    suspend fun validateGps(handoverId: String, latitude: Double, longitude: Double): Boolean
    suspend fun verifyQrCode(handoverId: String, qrCode: String)
    suspend fun confirmInspection(handoverId: String, passed: Boolean): Pair<String?, String?>
    suspend fun submitEvidencePhotos(handoverId: String, photoBytes: List<ByteArray>)
    suspend fun submitVoiceSignature(
        handoverId: String,
        audioBytes: ByteArray,
        durationSeconds: Double,
        dynamicCode: String? = null,
        spokenTranscript: String? = null
    )
    suspend fun freezeHandover(handoverId: String, reason: String)
    suspend fun getCertificate(handoverId: String): DigitalCertificate
    suspend fun submitReview(handoverId: String, rating: Int, comment: String?)
}