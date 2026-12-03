package com.example.securehandover.features.profile.presentation.state

import com.example.securehandover.features.profile.domain.model.*

data class ProfileUiState(
    val isLoading: Boolean = false,
    val isSaving: Boolean = false,
    val profile: UserProfile? = null,
    val certificates: List<DigitalCertificate> = emptyList(),
    val paymentMethods: List<PaymentMethod> = emptyList(),
    val deletingPaymentMethodId: String? = null,
    val preferences: UserPreferences? = null,
    val faqs: List<FaqItem> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val defaultPaymentSubtitle: String
        get() {
            val method = paymentMethods.firstOrNull { it.isDefault } ?: paymentMethods.firstOrNull()
            return if (method != null) {
                val typeLabel = if (method.type.equals("CREDITO", ignoreCase = true)) "Crédito" else "Débito"
                "$typeLabel terminación ${method.lastFour}"
            } else {
                "Agrega una tarjeta de débito o crédito"
            }
        }

    val identitySubtitle: String
        get() {
            val current = profile ?: return "Verifica tu identidad para operar"
            return when {
                current.isIdentityVerified -> "Identidad verificada · revisa tus datos"
                current.verificationStatus == "in_review" -> "Documentación en revisión"
                else -> "Verifica tu identidad para operar"
            }
        }
}