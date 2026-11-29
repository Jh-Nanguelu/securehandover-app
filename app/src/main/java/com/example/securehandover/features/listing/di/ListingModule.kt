package com.example.securehandover.features.listing.di

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import com.example.securehandover.features.auth.data.datasource.AuthRemoteDataSource
import com.example.securehandover.features.listing.data.datasource.ListingRemoteDataSource
import com.example.securehandover.features.listing.data.repository.ListingRepositoryImpl
import com.example.securehandover.features.listing.domain.repository.ListingRepository
import com.example.securehandover.features.listing.domain.usecase.CreateListingUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ListingModule {

    @Provides
    @Singleton
    fun provideListingRemoteDataSource(
        httpClient: HttpClient,
        authRemoteDataSource: AuthRemoteDataSource,
        json: Json,
        @ApplicationContext context: Context
    ): ListingRemoteDataSource {
        return ListingRemoteDataSource(httpClient, authRemoteDataSource, json, context)
    }

    @Provides
    @Singleton
    fun provideListingRepository(
        remoteDataSource: ListingRemoteDataSource
    ): ListingRepository {
        return ListingRepositoryImpl(remoteDataSource)
    }

    @Provides
    @Singleton
    fun provideCreateListingUseCase(
        repository: ListingRepository
    ): CreateListingUseCase {
        return CreateListingUseCase(repository)
    }
}
