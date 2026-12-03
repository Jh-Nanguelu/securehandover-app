package com.example.securehandover.features.home.data.datasource

import com.example.securehandover.features.home.data.model.ListingDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

class HomeRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun getListings(
        category: String? = null,
        search: String? = null,
        limit: Int = 20,
        offset: Int = 0
    ): List<ListingDto> {
        return try {
            val cleanSearch = search?.trim()
            val response = httpClient.get("listings") {
                if (!category.isNullOrBlank() && category != "Todo") {
                    parameter("category", category)
                }
                if (!cleanSearch.isNullOrBlank()) {
                    parameter("search", cleanSearch)
                }
                parameter("limit", limit)
                parameter("offset", offset)
            }

            if (!response.status.isSuccess()) {
                return emptyList()
            }

            val rawJson = response.bodyAsText()
            val root = json.parseToJsonElement(rawJson).jsonObject
            val dataElement = root["data"] ?: return emptyList()

            json.decodeFromJsonElement<List<ListingDto>>(dataElement)
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}