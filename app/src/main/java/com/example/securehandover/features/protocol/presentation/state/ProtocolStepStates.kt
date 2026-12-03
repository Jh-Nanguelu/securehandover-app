package com.example.securehandover.features.protocol.presentation.state

import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import java.text.NumberFormat
import java.util.Locale

fun Double.formatMxn(): String {
    val formatted = NumberFormat.getNumberInstance(Locale.US).apply {
        minimumFractionDigits = 0
        maximumFractionDigits = 0
    }.format(this)
    return "$$formatted MXN"
}

data class ProtocolSharedUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val handover: ProtocolHandover? = null,
    val certificate: DigitalCertificate? = null,
    val showFreezeDialog: Boolean = false,
    val infoMessage: String? = null,
    val errorMessage: String? = null
) {
    val formattedAgreedAmount: String
        get() = (handover?.agreedAmountMxn ?: 0.0).formatMxn()
}

data class Step1GpsUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val handover: ProtocolHandover? = null,
    val distanceMeters: Int? = null,
    val infoMessage: String? = null,
    val errorMessage: String? = null
) {
    val formattedAgreedAmount: String get() = (handover?.agreedAmountMxn ?: 0.0).formatMxn()
}

data class Step2QrUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val handover: ProtocolHandover? = null,
    val sellerAuthorizedLocally: Boolean = false,
    val serverPin: String? = null,
    val serverQrPayload: String? = null,
    val manualPinInput: String = "",
    val biometricMessage: String? = null,
    val showQrScanner: Boolean = false,
    val errorMessage: String? = null
) {
    val formattedAgreedAmount: String get() = (handover?.agreedAmountMxn ?: 0.0).formatMxn()
    val isSeller: Boolean get() = handover?.isSeller ?: false
    val sellerCodeUnlocked: Boolean get() = sellerAuthorizedLocally || (handover?.currentStep ?: 0) >= 3
    val buyerQrVerified: Boolean get() = (handover?.currentStep ?: 0) >= 3
}

data class Step3PhotoUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val handover: ProtocolHandover? = null,
    val photos: Map<Int, ByteArray> = emptyMap(),
    val activeSlot: Int = 0,
    val cameraError: String? = null,
    val errorMessage: String? = null
) {
    val formattedAgreedAmount: String get() = (handover?.agreedAmountMxn ?: 0.0).formatMxn()
    val capturedCount: Int get() = photos.size
}

data class VoiceChallenge(
    val word1: String = "LIMA",
    val num1: Int = 47,
    val word2: String = "NUBE",
    val num2: Int = 92
) {
    val displayCode: String get() = "$word1 $num1 · $word2 $num2"
    val spokenCodeFragment: String get() = "$word1 $num1, $word2 $num2"
}

data class Step4VoiceUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val handover: ProtocolHandover? = null,
    val challenge: VoiceChallenge = VoiceChallenge(),
    val remainingSeconds: Int = 120,
    val isRecording: Boolean = false,
    val audioPath: String? = null,
    val durationSeconds: Double = 0.0,
    val liveTranscript: String = "",
    val isPhraseValid: Boolean = false,
    val validationMessage: String? = null,
    val errorMessage: String? = null
) {
    val formattedAgreedAmount: String get() = (handover?.agreedAmountMxn ?: 0.0).formatMxn()
    val formattedTimer: String get() = "%02d:%02d".format(remainingSeconds / 60, remainingSeconds % 60)
    val hasValidRecording: Boolean get() = !audioPath.isNullOrBlank() && !isRecording && isPhraseValid
}