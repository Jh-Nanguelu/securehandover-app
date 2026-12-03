package com.example.securehandover.features.offer.di

import com.example.securehandover.features.offer.data.datasource.OfferRemoteDataSource
import com.example.securehandover.features.offer.data.datasource.PaymentCardLocalDataSource
import com.example.securehandover.features.offer.data.repository.OfferRepositoryImpl
import com.example.securehandover.features.offer.domain.repository.OfferRepository
import com.example.securehandover.features.offer.domain.usecase.AddPaymentCardUseCase
import com.example.securehandover.features.offer.domain.usecase.CreateOfferUseCase
import com.example.securehandover.features.offer.domain.usecase.GetOfferListingUseCase
import com.example.securehandover.features.offer.domain.usecase.GetSavedPaymentCardsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object OfferModule {

    @Provides
    @Singleton
    fun provideOfferRemoteDataSource(
        httpClient: HttpClient,
        json: Json
    ): OfferRemoteDataSource = OfferRemoteDataSource(httpClient, json)

    @Provides
    @Singleton
    fun provideOfferRepository(
        remoteDataSource: OfferRemoteDataSource,
        cardLocalDataSource: PaymentCardLocalDataSource
    ): OfferRepository = OfferRepositoryImpl(remoteDataSource, cardLocalDataSource)

    @Provides
    fun provideGetOfferListingUseCase(repository: OfferRepository) =
        GetOfferListingUseCase(repository)

    @Provides
    fun provideGetSavedPaymentCardsUseCase(repository: OfferRepository) =
        GetSavedPaymentCardsUseCase(repository)

    @Provides
    fun provideAddPaymentCardUseCase(repository: OfferRepository) =
        AddPaymentCardUseCase(repository)

    @Provides
    fun provideCreateOfferUseCase(repository: OfferRepository) =
        CreateOfferUseCase(repository)
}