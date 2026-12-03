package com.example.securehandover.features.product.domain.usecase

import com.example.securehandover.features.product.domain.model.ProductDetail
import com.example.securehandover.features.product.domain.repository.ProductRepository
import javax.inject.Inject

class GetProductDetailUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(listingId: String): Result<ProductDetail> {
        return repository.getProductDetail(listingId)
    }
}

class AskProductQuestionUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(listingId: String, question: String): Result<Unit> {
        val cleanQuestion = question.trim()
        if (cleanQuestion.length < 5) {
            return Result.failure(IllegalArgumentException("La pregunta debe tener al menos 5 caracteres."))
        }
        return repository.askQuestion(listingId, cleanQuestion)
    }
}

class AnswerProductQuestionUseCase @Inject constructor(
    private val repository: ProductRepository
) {
    suspend operator fun invoke(questionId: String, answer: String): Result<Unit> {
        val cleanAnswer = answer.trim()
        if (cleanAnswer.length < 2) {
            return Result.failure(IllegalArgumentException("La respuesta debe tener al menos 2 caracteres."))
        }
        return repository.answerQuestion(questionId, cleanAnswer)
    }
}