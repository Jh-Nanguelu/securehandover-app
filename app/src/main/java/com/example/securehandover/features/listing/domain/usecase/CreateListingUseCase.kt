package com.example.securehandover.features.listing.domain.usecase

import android.net.Uri
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.listing.domain.repository.ListingRepository
import javax.inject.Inject

class CreateListingUseCase @Inject constructor(
    private val repository: ListingRepository
) {
    suspend fun getMyListings(): Result<List<Listing>> = repository.getMyListings()

    suspend operator fun invoke(
        title: String,
        category: String,
        condition: String,
        description: String,
        priceMxn: Double,
        locationZone: String,
        status: String = "active",
        imageUrls: List<String> = emptyList(),
        photoUris: List<Uri> = emptyList()
    ): Result<Listing> {
        return repository.createListing(
            title = title,
            category = category,
            condition = condition,
            description = description,
            priceMxn = priceMxn,
            locationZone = locationZone,
            status = status,
            imageUrls = imageUrls,
            photoUris = photoUris
        )
    }

    suspend fun updateListingStatus(id: String, status: String): Result<Unit> =
        repository.updateListingStatus(id, status)
}
