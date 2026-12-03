package com.example.securehandover.features.profile.domain.usecase

import com.example.securehandover.features.profile.domain.model.*
import com.example.securehandover.features.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class GetProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): UserProfile = repository.getProfile()
}

class UpdateProfileUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        visibleName: String?,
        fullName: String?,
        phone: String?,
        locationZone: String?
    ): UserProfile = repository.updateProfile(visibleName, fullName, phone, locationZone)
}

class GetCertificatesUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): List<DigitalCertificate> = repository.getCertificates()
}

class GetPaymentMethodsUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): List<PaymentMethod> = repository.getPaymentMethods()
}

class AddPaymentMethodUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        token: String,
        lastFour: String,
        brand: String,
        type: String,
        holderName: String?,
        isDefault: Boolean
    ): PaymentMethod = repository.addPaymentMethod(token, lastFour, brand, type, holderName, isDefault)
}

class DeletePaymentMethodUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(id: String) = repository.deletePaymentMethod(id)
}

class GetPreferencesUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(): UserPreferences = repository.getPreferences()
}

class UpdatePreferencesUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(
        notificationsEnabled: Boolean,
        publicLocationApprox: Boolean
    ): UserPreferences = repository.updatePreferences(notificationsEnabled, publicLocationApprox)
}

class GetFaqsUseCase @Inject constructor(
    private val repository: ProfileRepository
) {
    suspend operator fun invoke(category: String? = null): List<FaqItem> = repository.getFaqs(category)
}
