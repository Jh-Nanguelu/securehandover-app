package com.example.securehandover.features.product.data.repository

import android.util.Base64
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import com.example.securehandover.features.product.data.datasource.ProductRemoteDataSource
import com.example.securehandover.features.product.data.mapper.toDomain
import com.example.securehandover.features.product.domain.model.ProductDetail
import com.example.securehandover.features.product.domain.repository.ProductRepository
import org.json.JSONObject
import javax.inject.Inject

class ProductRepositoryImpl @Inject constructor(
    private val remoteDataSource: ProductRemoteDataSource,
    private val authLocalDataSource: AuthLocalDataSource
) : ProductRepository {

    override suspend fun getProductDetail(listingId: String): Result<ProductDetail> {
        return runCatching {
            val dto = remoteDataSource.getProductById(listingId)
            val currentUserId = resolveCurrentUserId()
            dto.toDomain(currentUserId = currentUserId)
        }
    }

    override suspend fun askQuestion(listingId: String, question: String): Result<Unit> {
        return runCatching {
            remoteDataSource.askQuestion(listingId, question)
        }
    }

    override suspend fun answerQuestion(questionId: String, answer: String): Result<Unit> {
        return runCatching {
            remoteDataSource.answerQuestion(questionId, answer)
        }
    }

    private suspend fun resolveCurrentUserId(): String? {
        authLocalDataSource.getUser()?.id?.takeIf { it.isNotBlank() }?.let { return it }
        val token = authLocalDataSource.getAccessToken() ?: return null
        return runCatching {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payloadBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            JSONObject(String(payloadBytes, Charsets.UTF_8))
                .optString("sub")
                .takeIf { it.isNotBlank() }
        }.getOrNull()
    }
}