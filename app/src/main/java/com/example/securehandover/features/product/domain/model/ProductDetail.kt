package com.example.securehandover.features.product.domain.model

data class ProductDetail(
    val id: String,
    val sellerId: String,
    val title: String,
    val category: String,
    val condition: String,
    val description: String,
    val priceMxn: Double,
    val locationZone: String,
    val status: String,
    val imageUrls: List<String>,
    val seller: ProductSeller?,
    val questions: List<ProductQuestion>,
    val isOwner: Boolean
)

data class ProductSeller(
    val id: String,
    val visibleName: String,
    val avatarUrl: String?,
    val isIdentityVerified: Boolean,
    val reputationRating: Double?,
    val certifiedHandoversCount: Int,
    val locationZone: String?
)

data class ProductQuestion(
    val id: String,
    val askerName: String,
    val question: String,
    val answer: String?
)