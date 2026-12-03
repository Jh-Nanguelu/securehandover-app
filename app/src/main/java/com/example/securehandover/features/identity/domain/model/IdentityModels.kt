package com.example.securehandover.features.identity.domain.model

enum class IneSide {
    FRONT,
    BACK
}

enum class LivenessStep(val instruction: String) {
    ALIGN_FACE("Centra tu rostro dentro del óvalo con buena luz"),
    BLINK_EYES("Parpadea ambos ojos ahora"),
    TURN_HEAD("Gira levemente tu cabeza a la derecha"),
    LOOK_STRAIGHT("Mira de frente un segundo..."),
    CAPTURED("¡Identidad facial confirmada!")
}

data class FrameAnalysisResult(
    val isValid: Boolean,
    val feedbackMessage: String,
    val extractedCurp: String? = null,
    val nextLivenessStep: LivenessStep? = null
)

data class IdentityVerificationStatus(
    val isVerified: Boolean,
    val status: String
)