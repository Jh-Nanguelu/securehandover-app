package com.example.securehandover.features.identity.domain.usecase

import android.graphics.Bitmap
import com.example.securehandover.features.identity.domain.model.FrameAnalysisResult
import com.example.securehandover.features.identity.domain.model.IdentityVerificationStatus
import com.example.securehandover.features.identity.domain.model.IneSide
import com.example.securehandover.features.identity.domain.model.LivenessStep
import com.example.securehandover.features.identity.domain.repository.IdentityRepository
import javax.inject.Inject

class GetIdentityStatusUseCase @Inject constructor(
    private val repository: IdentityRepository
) {
    suspend operator fun invoke(): Result<IdentityVerificationStatus> =
        repository.getVerificationStatus()
}

class AnalyzeIneFrameUseCase @Inject constructor(
    private val repository: IdentityRepository
) {
    suspend operator fun invoke(
        bitmap: Bitmap,
        side: IneSide,
        frontBytes: ByteArray?
    ): FrameAnalysisResult = repository.analyzeIneFrame(bitmap, side, frontBytes)
}

class AnalyzeSelfieFrameUseCase @Inject constructor(
    private val repository: IdentityRepository
) {
    suspend operator fun invoke(
        bitmap: Bitmap,
        currentStep: LivenessStep
    ): FrameAnalysisResult = repository.analyzeSelfieFrame(bitmap, currentStep)
}

class SubmitIdentityVerificationUseCase @Inject constructor(
    private val repository: IdentityRepository
) {
    suspend operator fun invoke(
        frontJpeg: ByteArray,
        backJpeg: ByteArray,
        selfieJpeg: ByteArray,
        curp: String?
    ): Result<Unit> = repository.submitIneVerification(frontJpeg, backJpeg, selfieJpeg, curp)
}