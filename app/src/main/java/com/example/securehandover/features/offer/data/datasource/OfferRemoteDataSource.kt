package com.example.securehandover.features.offer.data.datasource

import com.example.securehandover.features.offer.data.model.CreateOfferResponseDto
import com.example.securehandover.features.offer.data.model.OfferListingDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import javax.inject.Inject

class OfferRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun getListingSummary(listingId: String): OfferListingDto {
        val response = httpClient.get("listings/$listingId")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(extractError(raw, "No se pudo cargar la publicación"))
        }
        val dataElement = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Publicación no encontrada")
        return json.decodeFromJsonElement<OfferListingDto>(dataElement)
    }

    suspend fun createOffer(
        listingId: String,
        offerAmount: Double,
        paymentMethod: String
    ): CreateOfferResponseDto {
        val response = httpClient.post("offers") {
            contentType(ContentType.Application.Json)
            setBody(
                buildJsonObject {
                    put("listing_id", listingId)
                    put("offer_amount", offerAmount)
                    put("payment_method", paymentMethod)
                }.toString()
            )
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(extractError(raw, "No se pudo enviar la oferta"))
        }
        val dataElement = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta inesperada del servidor")
        return json.decodeFromJsonElement<CreateOfferResponseDto>(dataElement)
    }

    suspend fun acceptOffer(offerId: String): String {
        val response = httpClient.patch("offers/$offerId/accept")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(extractError(raw, "No se pudo aceptar la oferta"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]?.jsonObject
        return data?.get("handover_id")?.jsonPrimitive?.contentOrNull.orEmpty()
    }

    suspend fun rejectOffer(offerId: String) {
        val response = httpClient.patch("offers/$offerId/reject")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(extractError(raw, "No se pudo rechazar la oferta"))
        }
    }

    private fun extractError(raw: String, fallback: String): String {
        return runCatching {
            json.parseToJsonElement(raw).jsonObject["error"]?.jsonObject
                ?.get("message")?.jsonPrimitive?.contentOrNull
                ?.takeIf { it.isNotBlank() }
        }.getOrNull() ?: fallback
    }
}