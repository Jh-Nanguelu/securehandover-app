package com.example.securehandover.features.identity.domain.repository

import android.graphics.Bitmap
import com.example.securehandover.features.identity.domain.model.FrameAnalysisResult
import com.example.securehandover.features.identity.domain.model.IdentityVerificationStatus
import com.example.securehandover.features.identity.domain.model.IneSide
import com.example.securehandover.features.identity.domain.model.LivenessStep

interface IdentityRepository {
    suspend fun getVerificationStatus(): Result<IdentityVerificationStatus>
    suspend fun analyzeIneFrame(bitmap: Bitmap, side: IneSide, frontBytes: ByteArray?): FrameAnalysisResult
    suspend fun analyzeSelfieFrame(bitmap: Bitmap, currentStep: LivenessStep): FrameAnalysisResult
    suspend fun submitIneVerification(
        frontJpeg: ByteArray,
        backJpeg: ByteArray,
        selfieJpeg: ByteArray,
        curp: String?
    ): Result<Unit>
}