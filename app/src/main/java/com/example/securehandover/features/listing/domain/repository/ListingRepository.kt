package com.example.securehandover.features.listing.domain.repository

import android.net.Uri
import com.example.securehandover.features.home.domain.model.Listing

interface ListingRepository {
    suspend fun getMyListings(): Result<List<Listing>>

    suspend fun createListing(
        title: String,
        category: String,
        condition: String,
        description: String,
        priceMxn: Double,
        locationZone: String,
        status: String = "active",
        imageUrls: List<String> = emptyList(),
        photoUris: List<Uri> = emptyList()
    ): Result<Listing>

    suspend fun updateListingStatus(id: String, status: String): Result<Unit>
}
