package com.example.securehandover.features.product.domain.repository

import com.example.securehandover.features.product.domain.model.ProductDetail

interface ProductRepository {
    suspend fun getProductDetail(listingId: String): Result<ProductDetail>
    suspend fun askQuestion(listingId: String, question: String): Result<Unit>
    suspend fun answerQuestion(questionId: String, answer: String): Result<Unit>
}