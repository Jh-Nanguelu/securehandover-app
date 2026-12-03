package com.example.securehandover.features.protocol.data.repository

import com.example.securehandover.features.protocol.data.datasource.ProtocolRemoteDataSource
import com.example.securehandover.features.protocol.data.mapper.toDomain
import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import javax.inject.Inject

class ProtocolRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProtocolRemoteDataSource
) : ProtocolRepository {

    override suspend fun getHandover(handoverId: String): ProtocolHandover =
        remoteDataSource.getHandover(handoverId).toDomain()

    override suspend fun updateMeetingPoint(
        handoverId: String,
        name: String,
        lat: Double,
        lng: Double,
        scheduledAt: String?
    ) = remoteDataSource.updateMeetingPoint(handoverId, name, lat, lng, scheduledAt)

    override suspend fun validateGps(handoverId: String, latitude: Double, longitude: Double): Boolean =
        remoteDataSource.stepGps(handoverId, latitude, longitude)

    override suspend fun verifyQrCode(handoverId: String, qrCode: String) =
        remoteDataSource.stepVerifyQr(handoverId, qrCode)

    override suspend fun confirmInspection(handoverId: String, passed: Boolean): Pair<String?, String?> =
        remoteDataSource.stepInspection(handoverId, passed)

    override suspend fun submitEvidencePhotos(handoverId: String, photoBytes: List<ByteArray>) {
        val paths = photoBytes.map { bytes ->
            remoteDataSource.uploadSignedFile(
                handoverId = handoverId,
                fileType = "photo",
                fileExt = "jpg",
                contentType = "image/jpeg",
                bytes = bytes
            )
        }
        remoteDataSource.stepEvidence(handoverId, paths)
    }

    override suspend fun submitVoiceSignature(
        handoverId: String,
        audioBytes: ByteArray,
        durationSeconds: Double,
        dynamicCode: String?,
        spokenTranscript: String?
    ) {
        val path = remoteDataSource.uploadSignedFile(
            handoverId = handoverId,
            fileType = "audio",
            fileExt = "m4a",
            contentType = "audio/mp4",
            bytes = audioBytes
        )
        remoteDataSource.stepVoiceSignature(
            handoverId = handoverId,
            audioPath = path,
            durationSeconds = durationSeconds,
            dynamicCode = dynamicCode,
            spokenTranscript = spokenTranscript
        )
    }

    override suspend fun freezeHandover(handoverId: String, reason: String) =
        remoteDataSource.freezeHandover(handoverId, reason)

    override suspend fun getCertificate(handoverId: String): DigitalCertificate =
        remoteDataSource.getCertificate(handoverId).toDomain()

    override suspend fun submitReview(handoverId: String, rating: Int, comment: String?) =
        remoteDataSource.submitReview(handoverId, rating, comment)
}