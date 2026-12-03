package com.example.securehandover.features.protocol.domain.usecase

import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import javax.inject.Inject

class GetProtocolHandoverUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String): ProtocolHandover = repository.getHandover(handoverId)
}

class ValidateProtocolGpsUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String, latitude: Double, longitude: Double): Boolean =
        repository.validateGps(handoverId, latitude, longitude)
}

class VerifyProtocolQrUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String, qrCode: String) =
        repository.verifyQrCode(handoverId, qrCode)
}

class ConfirmProtocolInspectionUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String, passed: Boolean): Pair<String?, String?> =
        repository.confirmInspection(handoverId, passed)
}

class SubmitProtocolEvidenceUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String, photoBytes: List<ByteArray>) =
        repository.submitEvidencePhotos(handoverId, photoBytes)
}

class SubmitProtocolVoiceUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(
        handoverId: String,
        audioBytes: ByteArray,
        durationSeconds: Double,
        dynamicCode: String? = null,
        spokenTranscript: String? = null
    ) = repository.submitVoiceSignature(handoverId, audioBytes, durationSeconds, dynamicCode, spokenTranscript)
}

class FreezeProtocolHandoverUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String, reason: String) =
        repository.freezeHandover(handoverId, reason)
}

class SubmitProtocolReviewUseCase @Inject constructor(
    private val repository: ProtocolRepository
) {
    suspend operator fun invoke(handoverId: String, rating: Int, comment: String?) =
        repository.submitReview(handoverId, rating, comment)
}
