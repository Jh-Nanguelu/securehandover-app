package com.example.securehandover.features.identity.presentation.state

import com.example.securehandover.features.identity.domain.model.IneSide
import com.example.securehandover.features.identity.domain.model.LivenessStep

data class IdentityUiState(
    val activeIneSide: IneSide = IneSide.FRONT,
    val frontImage: ByteArray? = null,
    val backImage: ByteArray? = null,
    val selfieImage: ByteArray? = null,
    val extractedCurp: String? = null,
    val liveFeedback: String = "Coloca el frente de tu INE dentro del marco",
    val livenessStep: LivenessStep = LivenessStep.ALIGN_FACE,
    val isSubmitting: Boolean = false,
    val isVerified: Boolean = false,
    val errorMessage: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as IdentityUiState

        if (isSubmitting != other.isSubmitting) return false
        if (isVerified != other.isVerified) return false
        if (activeIneSide != other.activeIneSide) return false
        if (!frontImage.contentEquals(other.frontImage)) return false
        if (!backImage.contentEquals(other.backImage)) return false
        if (!selfieImage.contentEquals(other.selfieImage)) return false
        if (extractedCurp != other.extractedCurp) return false
        if (liveFeedback != other.liveFeedback) return false
        if (livenessStep != other.livenessStep) return false
        if (errorMessage != other.errorMessage) return false

        return true
    }

    override fun hashCode(): Int {
        var result = isSubmitting.hashCode()
        result = 31 * result + isVerified.hashCode()
        result = 31 * result + activeIneSide.hashCode()
        result = 31 * result + (frontImage?.contentHashCode() ?: 0)
        result = 31 * result + (backImage?.contentHashCode() ?: 0)
        result = 31 * result + (selfieImage?.contentHashCode() ?: 0)
        result = 31 * result + extractedCurp.hashCode()
        result = 31 * result + liveFeedback.hashCode()
        result = 31 * result + livenessStep.hashCode()
        result = 31 * result + errorMessage.hashCode()
        return result
    }
}