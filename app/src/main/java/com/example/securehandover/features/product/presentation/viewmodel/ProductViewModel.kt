package com.example.securehandover.features.product.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.product.domain.usecase.AnswerProductQuestionUseCase
import com.example.securehandover.features.product.domain.usecase.AskProductQuestionUseCase
import com.example.securehandover.features.product.domain.usecase.GetProductDetailUseCase
import com.example.securehandover.features.product.presentation.state.ProductDetailUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductViewModel @Inject constructor(
    private val getProductDetailUseCase: GetProductDetailUseCase,
    private val askProductQuestionUseCase: AskProductQuestionUseCase,
    private val answerProductQuestionUseCase: AnswerProductQuestionUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProductDetailUiState())
    val uiState: StateFlow<ProductDetailUiState> = _uiState.asStateFlow()

    fun loadProduct(listingId: String) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    questionError = null
                )
            }

            getProductDetailUseCase(listingId)
                .onSuccess { product ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            product = product
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar la publicación."
                        )
                    }
                }
        }
    }

    fun askQuestion(listingId: String, question: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isAskingQuestion = true, questionError = null) }
            askProductQuestionUseCase(listingId, question)
                .onSuccess {
                    _uiState.update { it.copy(isAskingQuestion = false) }
                    loadProduct(listingId)
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isAskingQuestion = false,
                            questionError = error.message ?: "No se pudo enviar la pregunta."
                        )
                    }
                }
        }
    }

    fun answerQuestion(questionId: String, answer: String, onSuccess: () -> Unit) {
        val cleanAnswer = answer.trim()
        viewModelScope.launch {
            _uiState.update { it.copy(answeringQuestionId = questionId, questionError = null) }
            answerProductQuestionUseCase(questionId, cleanAnswer)
                .onSuccess {
                    _uiState.update { state ->
                        val updatedProduct = state.product?.copy(
                            questions = state.product.questions.map { q ->
                                if (q.id == questionId) q.copy(answer = cleanAnswer) else q
                            }
                        )
                        state.copy(
                            answeringQuestionId = null,
                            product = updatedProduct
                        )
                    }
                    onSuccess()
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            answeringQuestionId = null,
                            questionError = error.message ?: "No se pudo guardar la respuesta."
                        )
                    }
                }
        }
    }

    fun clearQuestionError() {
        _uiState.update { it.copy(questionError = null) }
    }
}