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
    val errorMessage: String? = null
) {
    val formattedAgreedAmount: String
        get() {
            val amount = handover?.agreedAmountMxn ?: 0.0
            val formatter = NumberFormat.getCurrencyInstance(Locale.US).apply {
                minimumFractionDigits = 0
                maximumFractionDigits = 0
            }
            return "${formatter.format(amount)} MXN"
        }
}