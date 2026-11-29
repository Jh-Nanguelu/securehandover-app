package com.example.securehandover.features.home.data.datasource

import com.example.securehandover.features.home.data.model.ListingDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.buildJsonObject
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
            val response = httpClient.get("listings") {
                if (!category.isNullOrBlank() && category != "Todo") {
                    parameter("category", category)
                }
                if (!search.isNullOrBlank()) {
                    parameter("search", search)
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

    suspend fun getListingById(id: String): ListingDto? {
        return try {
            val response = httpClient.get("listings/$id")
            if (!response.status.isSuccess()) return null

            val rawJson = response.bodyAsText()
            val root = json.parseToJsonElement(rawJson).jsonObject
            val dataElement = root["data"] ?: return null

            json.decodeFromJsonElement<ListingDto>(dataElement)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun postQuestion(listingId: String, question: String): Boolean {
        return try {
            val response = httpClient.post("listings/$listingId/questions") {
                setBody(mapOf("question" to question))
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun answerQuestion(questionId: String, answer: String): Boolean {
        return try {
            val response = httpClient.post("listings/questions/$questionId/answer") {
                setBody(buildJsonObject { put("answer", answer) }.toString())
            }
            response.status.isSuccess()
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }

    suspend fun askQuestion(listingId: String, question: String) {
        val response = httpClient.post("listings/$listingId/questions") {
            setBody(buildJsonObject { put("question", question) }.toString())
        }
        if (!response.status.isSuccess()) throw IllegalStateException("No se pudo publicar la pregunta")
    }
}
