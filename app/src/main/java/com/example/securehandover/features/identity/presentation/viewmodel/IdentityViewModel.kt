package com.example.securehandover.features.identity.presentation.viewmodel

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.identity.domain.model.IneSide
import com.example.securehandover.features.identity.domain.model.LivenessStep
import com.example.securehandover.features.identity.domain.usecase.AnalyzeIneFrameUseCase
import com.example.securehandover.features.identity.domain.usecase.AnalyzeSelfieFrameUseCase
import com.example.securehandover.features.identity.domain.usecase.SubmitIdentityVerificationUseCase
import com.example.securehandover.features.identity.presentation.state.IdentityUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class IdentityViewModel @Inject constructor(
    private val analyzeIneFrameUseCase: AnalyzeIneFrameUseCase,
    private val analyzeSelfieFrameUseCase: AnalyzeSelfieFrameUseCase,
    private val submitIdentityVerificationUseCase: SubmitIdentityVerificationUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(IdentityUiState())
    val uiState: StateFlow<IdentityUiState> = _uiState.asStateFlow()

    private var isProcessingFrame = false

    fun onIneFrameCaptured(bitmap: Bitmap) {
        val state = _uiState.value
        if (isProcessingFrame) return
        if (state.activeIneSide == IneSide.FRONT && state.frontImage != null) return
        if (state.activeIneSide == IneSide.BACK && state.backImage != null) return

        isProcessingFrame = true
        viewModelScope.launch {
            try {
                val result = analyzeIneFrameUseCase(
                    bitmap = bitmap,
                    side = state.activeIneSide,
                    frontBytes = state.frontImage
                )

                if (result.isValid) {
                    val jpeg = bitmapToJpeg(bitmap)
                    if (state.activeIneSide == IneSide.FRONT) {
                        _uiState.update {
                            it.copy(
                                frontImage = jpeg,
                                extractedCurp = result.extractedCurp ?: it.extractedCurp,
                                activeIneSide = IneSide.BACK,
                                liveFeedback = "Frente listo. Ahora voltea tu INE para capturar el reverso"
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                backImage = jpeg,
                                liveFeedback = "¡INE completa! Continúa a la selfie en vivo"
                            )
                        }
                    }
                } else {
                    _uiState.update { it.copy(liveFeedback = result.feedbackMessage) }
                }
            } finally {
                isProcessingFrame = false
            }
        }
    }

    fun resetIneCapture() {
        _uiState.update {
            it.copy(
                activeIneSide = IneSide.FRONT,
                frontImage = null,
                backImage = null,
                extractedCurp = null,
                liveFeedback = "Coloca el frente de tu INE dentro del marco",
                errorMessage = null
            )
        }
    }

    fun onSelfieFrameCaptured(bitmap: Bitmap) {
        val state = _uiState.value
        if (isProcessingFrame || state.selfieImage != null || state.isSubmitting) return

        isProcessingFrame = true
        viewModelScope.launch {
            try {
                val result = analyzeSelfieFrameUseCase(
                    bitmap = bitmap,
                    currentStep = state.livenessStep
                )

                val updatedStep = result.nextLivenessStep ?: state.livenessStep
                if (result.isValid && updatedStep == LivenessStep.CAPTURED) {
                    val selfieBytes = bitmapToJpeg(bitmap)
                    _uiState.update {
                        it.copy(
                            selfieImage = selfieBytes,
                            livenessStep = LivenessStep.CAPTURED,
                            liveFeedback = result.feedbackMessage
                        )
                    }
                    submitVerification()
                } else {
                    _uiState.update {
                        it.copy(
                            livenessStep = updatedStep,
                            liveFeedback = result.feedbackMessage
                        )
                    }
                }
            } finally {
                isProcessingFrame = false
            }
        }
    }

    fun retrySelfie() {
        _uiState.update {
            it.copy(
                selfieImage = null,
                livenessStep = LivenessStep.ALIGN_FACE,
                liveFeedback = LivenessStep.ALIGN_FACE.instruction,
                errorMessage = null
            )
        }
    }

    fun submitVerification() {
        val state = _uiState.value
        val front = state.frontImage ?: return
        val back = state.backImage ?: return
        val selfie = state.selfieImage ?: return
        if (state.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            submitIdentityVerificationUseCase(front, back, selfie, state.extractedCurp)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            isVerified = true,
                            liveFeedback = "¡Identidad verificada!"
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = error.message ?: "No se pudo validar tu identidad"
                        )
                    }
                }
        }
    }

    private fun bitmapToJpeg(bitmap: Bitmap): ByteArray =
        ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, 88, stream)
            stream.toByteArray()
        }
}