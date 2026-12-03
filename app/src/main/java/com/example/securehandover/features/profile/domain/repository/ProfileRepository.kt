package com.example.securehandover.features.profile.domain.repository

import com.example.securehandover.features.profile.domain.model.*

interface ProfileRepository {
    suspend fun getProfile(): UserProfile
    suspend fun updateProfile(
        visibleName: String?,
        fullName: String?,
        phone: String?,
        locationZone: String?
    ): UserProfile
    suspend fun getCertificates(): List<DigitalCertificate>
    suspend fun getPaymentMethods(): List<PaymentMethod>
    suspend fun addPaymentMethod(
        token: String,
        lastFour: String,
        brand: String,
        type: String,
        holderName: String?,
        isDefault: Boolean
    ): PaymentMethod
    suspend fun deletePaymentMethod(id: String)
    suspend fun getPreferences(): UserPreferences
    suspend fun updatePreferences(
        notificationsEnabled: Boolean,
        publicLocationApprox: Boolean = true
    ): UserPreferences
    suspend fun getFaqs(category: String? = null): List<FaqItem>
}