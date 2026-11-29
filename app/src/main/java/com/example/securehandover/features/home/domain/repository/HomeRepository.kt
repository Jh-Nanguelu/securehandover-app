package com.example.securehandover.features.home.domain.repository

import com.example.securehandover.features.home.domain.model.Listing

interface HomeRepository {
    suspend fun getListings(category: String? = null, search: String? = null): Result<List<Listing>>
    suspend fun getListingById(id: String): Result<Listing?>
}
