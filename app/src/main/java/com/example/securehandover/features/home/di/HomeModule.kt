package com.example.securehandover.features.home.di

import android.content.Context
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import com.example.securehandover.features.home.data.datasource.HomeLocalDataSource
import com.example.securehandover.features.home.data.datasource.HomeRemoteDataSource
import com.example.securehandover.features.home.data.repository.HomeRepositoryImpl
import com.example.securehandover.features.home.domain.repository.HomeRepository
import com.example.securehandover.features.home.domain.usecase.GetListingsUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object HomeModule {

    @Provides
    @Singleton
    fun provideHomeLocalDataSource(
        @ApplicationContext context: Context,
        authLocalDataSource: AuthLocalDataSource
    ): HomeLocalDataSource {
        return HomeLocalDataSource(context, authLocalDataSource)
    }

    @Provides
    @Singleton
    fun provideHomeRemoteDataSource(
        httpClient: HttpClient,
        json: Json
    ): HomeRemoteDataSource {
        return HomeRemoteDataSource(httpClient, json)
    }

    @Provides
    @Singleton
    fun provideHomeRepository(
        remoteDataSource: HomeRemoteDataSource
    ): HomeRepository {
        return HomeRepositoryImpl(remoteDataSource)
    }

    @Provides
    @Singleton
    fun provideGetListingsUseCase(
        repository: HomeRepository
    ): GetListingsUseCase {
        return GetListingsUseCase(repository)
    }
}