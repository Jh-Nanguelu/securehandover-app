package com.example.securehandover.features.product.data.mapper

import com.example.securehandover.features.product.data.model.ProductDetailDto
import com.example.securehandover.features.product.data.model.ProductQuestionDto
import com.example.securehandover.features.product.data.model.ProductSellerDto
import com.example.securehandover.features.product.domain.model.ProductDetail
import com.example.securehandover.features.product.domain.model.ProductQuestion
import com.example.securehandover.features.product.domain.model.ProductSeller

fun ProductDetailDto.toDomain(currentUserId: String?): ProductDetail {
    return ProductDetail(
        id = id,
        sellerId = sellerId,
        title = title,
        category = category,
        condition = condition,
        description = description,
        priceMxn = priceMxn,
        locationZone = locationZone.orEmpty(),
        status = status,
        imageUrls = images.sortedBy { it.orderIndex }.map { it.imageUrl },
        seller = seller?.toDomain(),
        questions = questions.map { it.toDomain() },
        isOwner = !currentUserId.isNullOrBlank() && sellerId == currentUserId
    )
}

fun ProductSellerDto.toDomain(): ProductSeller {
    return ProductSeller(
        id = id,
        visibleName = visibleName.ifBlank { "Vendedor" },
        avatarUrl = avatarUrl,
        isIdentityVerified = isIdentityVerified,
        reputationRating = reputationRating,
        certifiedHandoversCount = certifiedHandoversCount,
        locationZone = locationZone
    )
}

fun ProductQuestionDto.toDomain(): ProductQuestion {
    return ProductQuestion(
        id = id,
        askerName = asker?.visibleName ?: "Usuario",
        question = question,
        answer = answer
    )
}