package com.example.securehandover.features.identity.data.repository

import android.graphics.Bitmap
import com.example.securehandover.features.identity.data.datasource.IdentityRemoteDataSource
import com.example.securehandover.features.identity.data.datasource.NativeBiometricDataSource
import com.example.securehandover.features.identity.domain.model.FrameAnalysisResult
import com.example.securehandover.features.identity.domain.model.IdentityVerificationStatus
import com.example.securehandover.features.identity.domain.model.IneSide
import com.example.securehandover.features.identity.domain.model.LivenessStep
import com.example.securehandover.features.identity.domain.repository.IdentityRepository
import javax.inject.Inject

class IdentityRepositoryImpl @Inject constructor(
    private val remoteDataSource: IdentityRemoteDataSource,
    private val biometricDataSource: NativeBiometricDataSource
) : IdentityRepository {

    override suspend fun getVerificationStatus(): Result<IdentityVerificationStatus> =
        runCatching { remoteDataSource.getStatus() }

    override suspend fun analyzeIneFrame(
        bitmap: Bitmap,
        side: IneSide,
        frontBytes: ByteArray?
    ): FrameAnalysisResult = biometricDataSource.analyzeIne(bitmap, side, frontBytes)

    override suspend fun analyzeSelfieFrame(
        bitmap: Bitmap,
        currentStep: LivenessStep
    ): FrameAnalysisResult = biometricDataSource.analyzeSelfie(bitmap, currentStep)

    override suspend fun submitIneVerification(
        frontJpeg: ByteArray,
        backJpeg: ByteArray,
        selfieJpeg: ByteArray,
        curp: String?
    ): Result<Unit> = runCatching {
        remoteDataSource.submit(frontJpeg, backJpeg, selfieJpeg, curp)
    }
}