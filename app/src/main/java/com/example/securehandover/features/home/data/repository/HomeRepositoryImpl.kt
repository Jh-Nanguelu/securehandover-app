package com.example.securehandover.features.home.data.repository

import com.example.securehandover.features.home.data.datasource.HomeRemoteDataSource
import com.example.securehandover.features.home.data.mapper.toDomain
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.home.domain.repository.HomeRepository
import javax.inject.Inject

class HomeRepositoryImpl @Inject constructor(
    private val remoteDataSource: HomeRemoteDataSource
) : HomeRepository {

    override suspend fun getListings(
        category: String?,
        search: String?
    ): Result<List<Listing>> {
        return try {
            val dtoList = remoteDataSource.getListings(category = category, search = search)
            Result.success(dtoList.map { it.toDomain() })
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getListingById(id: String): Result<Listing?> {
        return try {
            val dto = remoteDataSource.getListingById(id)
            Result.success(dto?.toDomain())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
