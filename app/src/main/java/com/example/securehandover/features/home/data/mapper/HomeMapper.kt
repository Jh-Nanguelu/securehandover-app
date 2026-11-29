package com.example.securehandover.features.home.data.mapper

import com.example.securehandover.features.home.data.model.ListingDto
import com.example.securehandover.features.home.data.model.SellerDto
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.home.domain.model.Seller

fun ListingDto.toDomain(): Listing {
    return Listing(
        id = id,
        sellerId = sellerId,
        title = title,
        category = category,
        condition = condition,
        description = description,
        priceMxn = priceMxn,
        locationZone = locationZone.orEmpty().ifBlank { "Roma Norte, CDMX" },
        status = status,
        imageUrls = resolvedImageUrls,
        createdAt = createdAt,
        seller = seller?.toDomain(),
        questions = questions.map {
            com.example.securehandover.features.home.domain.model.ListingQuestion(
                id = it.id,
                askerName = it.asker?.visibleName ?: "Usuario",
                question = it.question,
                answer = it.answer
            )
        }
    )
}

fun SellerDto.toDomain(): Seller {
    return Seller(
        id = id,
        visibleName = visibleName.ifBlank { fullName.orEmpty().ifBlank { "Usuario" } },
        fullName = fullName,
        avatarUrl = avatarUrl,
        isIdentityVerified = isIdentityVerified,
        reputationRating = reputationRating ?: 0.0,
        certifiedHandoversCount = certifiedHandoversCount,
        locationZone = locationZone
    )
}
