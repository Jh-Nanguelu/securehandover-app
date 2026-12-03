package com.example.securehandover.features.product.data.datasource

import com.example.securehandover.features.product.data.model.ProductDetailDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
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
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import javax.inject.Inject

class ProductRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun getProductById(id: String): ProductDetailDto {
        val response = httpClient.get("listings/$id")
        val rawJson = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(extractErrorMessage(rawJson, "No se pudo cargar la publicación"))
        }

        val root = json.parseToJsonElement(rawJson).jsonObject
        val dataElement = root["data"]
            ?: throw IllegalStateException("No se encontró esta publicación.")
        return json.decodeFromJsonElement<ProductDetailDto>(dataElement)
    }

    suspend fun askQuestion(listingId: String, question: String) {
        val response = httpClient.post("listings/$listingId/questions") {
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("question", question) }.toString())
        }
        if (!response.status.isSuccess()) {
            val rawJson = response.bodyAsText()
            throw IllegalStateException(extractErrorMessage(rawJson, "No se pudo publicar la pregunta"))
        }
    }

    suspend fun answerQuestion(questionId: String, answer: String) {
        val response = httpClient.post("listings/questions/$questionId/answer") {
            contentType(ContentType.Application.Json)
            setBody(buildJsonObject { put("answer", answer) }.toString())
        }
        if (!response.status.isSuccess()) {
            val rawJson = response.bodyAsText()
            throw IllegalStateException(extractErrorMessage(rawJson, "No se pudo guardar la respuesta"))
        }
    }

    private fun extractErrorMessage(rawJson: String, fallback: String): String {
        return runCatching {
            val root = json.parseToJsonElement(rawJson).jsonObject
            root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content
                ?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: fallback
    }
}