package com.example.securehandover.features.home.domain.usecase

import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.home.domain.repository.HomeRepository
import javax.inject.Inject

class GetListingsUseCase @Inject constructor(
    private val repository: HomeRepository
) {
    suspend operator fun invoke(
        category: String? = null,
        search: String? = null
    ): Result<List<Listing>> {
        return repository.getListings(category = category, search = search)
    }

    suspend fun getListingById(id: String): Result<Listing?> = repository.getListingById(id)
}
