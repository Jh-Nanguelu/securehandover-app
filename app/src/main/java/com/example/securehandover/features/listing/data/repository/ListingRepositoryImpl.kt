package com.example.securehandover.features.listing.data.repository

import android.net.Uri
import com.example.securehandover.features.home.data.mapper.toDomain
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.listing.data.datasource.ListingRemoteDataSource
import com.example.securehandover.features.listing.domain.repository.ListingRepository
import javax.inject.Inject

class ListingRepositoryImpl @Inject constructor(
    private val remoteDataSource: ListingRemoteDataSource
) : ListingRepository {

    override suspend fun getMyListings(): Result<List<Listing>> {
        return try {
            Result.success(remoteDataSource.getMyListings().map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun createListing(
        title: String,
        category: String,
        condition: String,
        description: String,
        priceMxn: Double,
        locationZone: String,
        status: String,
        imageUrls: List<String>,
        photoUris: List<Uri>
    ): Result<Listing> {
        return try {
            val dto = remoteDataSource.createListing(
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
            Result.success(dto.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateListingStatus(id: String, status: String): Result<Unit> {
        return try {
            remoteDataSource.updateListingStatus(id, status)
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
