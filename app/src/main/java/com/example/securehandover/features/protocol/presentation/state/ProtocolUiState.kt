package com.example.securehandover.features.protocol.presentation.state

import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import java.text.NumberFormat
import java.util.Locale

data class ProtocolUiState(
    val isLoading: Boolean = false,
    val isSubmitting: Boolean = false,
    val handover: ProtocolHandover? = null,
    val certificate: DigitalCertificate? = null,
    val distanceMeters: Int? = null,
    val infoMessage: String? = null,
    val errorMessage: String? = null,
    val sellerAuthorizedLocally: Boolean = false,
    val manualPinInput: String = "",
    val biometricMessage: String? = null,
    val showQrScanner: Boolean = false,
    val showFreezeDialog: Boolean = false,
    val step3Photos: Map<Int, ByteArray> = emptyMap(),
    val step3ActiveSlot: Int = 0,
    val step3CameraError: String? = null
) {
    val formattedAgreedAmount: String
        get() {
            val amount = handover?.agreedAmountMxn ?: 0.0
            val formatted = NumberFormat.getNumberInstance(Locale.US).apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 0
            }.format(amount)
            return "$$formatted MXN"
        }

    val isSeller: Boolean
        get() = handover?.isSeller ?: false

    val sellerCodeUnlocked: Boolean
        get() = sellerAuthorizedLocally || (handover?.currentStep ?: 0) >= 3

    val buyerQrVerified: Boolean
        get() = (handover?.currentStep ?: 0) >= 3

    val step3CapturedCount: Int
        get() = step3Photos.size

    val isStep3ReadyToContinue: Boolean
        get() = step3Photos.containsKey(0) && step3Photos.containsKey(1)
}