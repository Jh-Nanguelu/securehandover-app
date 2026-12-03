package com.example.securehandover.features.product.presentation.state

import com.example.securehandover.features.product.domain.model.ProductDetail

data class ProductDetailUiState(
    val isLoading: Boolean = false,
    val product: ProductDetail? = null,
    val errorMessage: String? = null,
    val isAskingQuestion: Boolean = false,
    val answeringQuestionId: String? = null,
    val questionError: String? = null
) {
    val isOwner: Boolean
        get() = product?.isOwner == true
}