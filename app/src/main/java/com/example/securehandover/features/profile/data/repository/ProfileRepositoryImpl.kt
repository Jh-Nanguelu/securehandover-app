package com.example.securehandover.features.profile.data.repository

import com.example.securehandover.features.profile.data.datasource.ProfileRemoteDataSource
import com.example.securehandover.features.profile.data.mapper.toDomain
import com.example.securehandover.features.profile.domain.model.*
import com.example.securehandover.features.profile.domain.repository.ProfileRepository
import javax.inject.Inject

class ProfileRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource
) : ProfileRepository {

    override suspend fun getProfile(): UserProfile {
        val profileDto = remoteDataSource.getProfile()
        val identityDto = runCatching { remoteDataSource.getIdentityStatus() }.getOrNull()
        return profileDto.toDomain(identityDto)
    }

    override suspend fun updateProfile(
        visibleName: String?,
        fullName: String?,
        phone: String?,
        locationZone: String?
    ): UserProfile {
        val updated = remoteDataSource.updateProfile(visibleName, fullName, phone, locationZone)
        val identityDto = runCatching { remoteDataSource.getIdentityStatus() }.getOrNull()
        return updated.toDomain(identityDto)
    }

    override suspend fun getCertificates(): List<DigitalCertificate> =
        remoteDataSource.getCertificates().map { it.toDomain() }

    override suspend fun getPaymentMethods(): List<PaymentMethod> =
        remoteDataSource.getPaymentMethods().map { it.toDomain() }

    override suspend fun addPaymentMethod(
        token: String,
        lastFour: String,
        brand: String,
        type: String,
        holderName: String?,
        isDefault: Boolean
    ): PaymentMethod =
        remoteDataSource.addPaymentMethod(token, lastFour, brand, type, holderName, isDefault).toDomain()

    override suspend fun deletePaymentMethod(id: String) {
        remoteDataSource.deletePaymentMethod(id)
    }

    override suspend fun getPreferences(): UserPreferences =
        remoteDataSource.getPreferences().toDomain()

    override suspend fun updatePreferences(
        notificationsEnabled: Boolean,
        publicLocationApprox: Boolean
    ): UserPreferences =
        remoteDataSource.updatePreferences(notificationsEnabled, publicLocationApprox).toDomain()

    override suspend fun getFaqs(category: String?): List<FaqItem> =
        remoteDataSource.getFaqs(category).map { it.toDomain() }
}