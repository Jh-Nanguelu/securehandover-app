package com.example.securehandover.core.di

import com.example.securehandover.BuildConfig
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpSend
import io.ktor.client.plugins.plugin
import io.ktor.client.request.header
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import kotlinx.serialization.json.Json
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    const val API_BASE_URL = BuildConfig.BASE_URL

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
    }

    @Provides
    @Singleton
    fun provideHttpClient(
        localDataSource: AuthLocalDataSource
    ): HttpClient {
        val normalizedUrl = if (API_BASE_URL.isNotBlank() && !API_BASE_URL.endsWith("/")) {
            "$API_BASE_URL/"
        } else {
            API_BASE_URL
        }

        val client = HttpClient(Android) {
            install(DefaultRequest) {
                if (normalizedUrl.isNotBlank()) {
                    url(normalizedUrl)
                }
                header(HttpHeaders.ContentType, ContentType.Application.Json)
            }
        }

        client.plugin(HttpSend).intercept { request ->
            val token = localDataSource.getAccessToken()
            if (!token.isNullOrBlank() && !request.headers.contains(HttpHeaders.Authorization)) {
                request.header(HttpHeaders.Authorization, "Bearer $token")
            }
            execute(request)
        }

        return client
    }
}