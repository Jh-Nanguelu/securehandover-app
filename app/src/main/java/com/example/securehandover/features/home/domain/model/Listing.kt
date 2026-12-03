package com.example.securehandover.features.home.domain.model

data class Listing(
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
    val createdAt: String,
    val seller: Seller?,
    val questions: List<ListingQuestion> = emptyList()
)

data class Seller(
    val id: String,
    val visibleName: String,
    val fullName: String?,
    val avatarUrl: String?,
    val isIdentityVerified: Boolean,
    val reputationRating: Double,
    val certifiedHandoversCount: Int = 0,
    val locationZone: String? = null
)

data class ListingQuestion(
    val id: String,
    val askerName: String,
    val question: String,
    val answer: String?
)
