package com.example.securehandover.features.offer.data

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.contentOrNull
import javax.inject.Inject

class OfferRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun createOffer(listingId: String, offerAmount: Double, paymentMethod: String) {
        val response = httpClient.post("offers") {
            setBody(buildJsonObject {
                put("listing_id", listingId)
                put("offer_amount", offerAmount)
                put("payment_method", paymentMethod)
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val message = runCatching {
                json.parseToJsonElement(raw).jsonObject["error"]?.jsonObject
                    ?.get("message")?.jsonPrimitive?.contentOrNull
            }.getOrNull()
            throw IllegalStateException(message ?: "No se pudo enviar la oferta")
        }
    }
}
