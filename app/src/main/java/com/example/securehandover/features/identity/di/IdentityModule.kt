package com.example.securehandover.features.identity.di

import com.example.securehandover.features.identity.data.datasource.IdentityRemoteDataSource
import com.example.securehandover.features.identity.data.datasource.NativeBiometricDataSource
import com.example.securehandover.features.identity.data.repository.IdentityRepositoryImpl
import com.example.securehandover.features.identity.domain.repository.IdentityRepository
import com.example.securehandover.features.identity.domain.usecase.AnalyzeIneFrameUseCase
import com.example.securehandover.features.identity.domain.usecase.AnalyzeSelfieFrameUseCase
import com.example.securehandover.features.identity.domain.usecase.GetIdentityStatusUseCase
import com.example.securehandover.features.identity.domain.usecase.SubmitIdentityVerificationUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object IdentityModule {

    @Provides
    @Singleton
    fun provideIdentityRemoteDataSource(
        httpClient: HttpClient,
        json: Json
    ): IdentityRemoteDataSource = IdentityRemoteDataSource(httpClient, json)

    @Provides
    @Singleton
    fun provideIdentityRepository(
        remoteDataSource: IdentityRemoteDataSource,
        biometricDataSource: NativeBiometricDataSource
    ): IdentityRepository = IdentityRepositoryImpl(remoteDataSource, biometricDataSource)

    @Provides
    fun provideGetIdentityStatusUseCase(repository: IdentityRepository) =
        GetIdentityStatusUseCase(repository)

    @Provides
    fun provideAnalyzeIneFrameUseCase(repository: IdentityRepository) =
        AnalyzeIneFrameUseCase(repository)

    @Provides
    fun provideAnalyzeSelfieFrameUseCase(repository: IdentityRepository) =
        AnalyzeSelfieFrameUseCase(repository)

    @Provides
    fun provideSubmitIdentityVerificationUseCase(repository: IdentityRepository) =
        SubmitIdentityVerificationUseCase(repository)
}