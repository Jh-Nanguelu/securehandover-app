package com.example.securehandover.features.product.di

import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import com.example.securehandover.features.product.data.datasource.ProductRemoteDataSource
import com.example.securehandover.features.product.data.repository.ProductRepositoryImpl
import com.example.securehandover.features.product.domain.repository.ProductRepository
import com.example.securehandover.features.product.domain.usecase.AnswerProductQuestionUseCase
import com.example.securehandover.features.product.domain.usecase.AskProductQuestionUseCase
import com.example.securehandover.features.product.domain.usecase.GetProductDetailUseCase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProductModule {

    @Provides
    @Singleton
    fun provideProductRemoteDataSource(
        httpClient: HttpClient,
        json: Json
    ): ProductRemoteDataSource {
        return ProductRemoteDataSource(httpClient, json)
    }

    @Provides
    @Singleton
    fun provideProductRepository(
        remoteDataSource: ProductRemoteDataSource,
        authLocalDataSource: AuthLocalDataSource
    ): ProductRepository {
        return ProductRepositoryImpl(remoteDataSource, authLocalDataSource)
    }

    @Provides
    fun provideGetProductDetailUseCase(repository: ProductRepository): GetProductDetailUseCase {
        return GetProductDetailUseCase(repository)
    }

    @Provides
    fun provideAskProductQuestionUseCase(repository: ProductRepository): AskProductQuestionUseCase {
        return AskProductQuestionUseCase(repository)
    }

    @Provides
    fun provideAnswerProductQuestionUseCase(repository: ProductRepository): AnswerProductQuestionUseCase {
        return AnswerProductQuestionUseCase(repository)
    }
}