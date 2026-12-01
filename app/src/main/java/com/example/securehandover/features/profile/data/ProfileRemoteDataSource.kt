package com.example.securehandover.features.profile.data

import io.ktor.client.HttpClient
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

@Serializable
data class DigitalCertificateDto(
    val id: String = "",
    @SerialName("handover_id") val handoverId: String = "",
    @SerialName("certificate_code") val certificateCode: String = "",
    @SerialName("certificate_hash") val certificateHash: String = "",
    @SerialName("issued_at") val issuedAt: String = "",
    @SerialName("handover_code") val handoverCode: String? = null,
    val role: String = "",
    val listing: CertificateListingDto? = null
)

@Serializable
data class CertificateListingDto(
    val id: String = "",
    val title: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0
)

@Serializable
data class PaymentMethodDto(
    val id: String = "",
    val type: String = "",
    @SerialName("card_brand") val cardBrand: String = "",
    @SerialName("last_four") val lastFour: String = "",
    @SerialName("holder_name") val holderName: String? = null,
    @SerialName("is_default") val isDefault: Boolean = false
)

@Serializable
data class UserPreferencesDto(
    @SerialName("notifications_enabled") val notificationsEnabled: Boolean = true,
    @SerialName("public_location_approx") val publicLocationApprox: Boolean = true,
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class FaqDto(
    val id: String = "",
    val category: String = "",
    val question: String = "",
    val answer: String = "",
    @SerialName("order_index") val orderIndex: Int = 0
)

class ProfileRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun getCertificates(): List<DigitalCertificateDto> =
        getData("certificates", "No se pudieron cargar tus actas digitales")

    suspend fun getPaymentMethods(): List<PaymentMethodDto> =
        getData("profile/payment-methods", "No se pudieron cargar tus métodos de pago")

    suspend fun addPaymentMethod(
        token: String,
        lastFour: String,
        brand: String,
        type: String,
        holderName: String?,
        isDefault: Boolean
    ): PaymentMethodDto {
        val response = httpClient.post("profile/payment-methods") {
            setBody(buildJsonObject {
                put("token", token)
                put("last_four", lastFour)
                put("brand", brand)
                put("type", type)
                holderName?.takeIf { it.isNotBlank() }?.let { put("holder_name", it) }
                put("is_default", isDefault)
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("No se pudo guardar el método de pago: $raw")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al guardar el método de pago")
        return json.decodeFromJsonElement(data)
    }

    suspend fun deletePaymentMethod(id: String) {
        val response = httpClient.delete("profile/payment-methods/$id")
        if (!response.status.isSuccess()) {
            throw IllegalStateException("No se pudo eliminar el método de pago: ${response.bodyAsText()}")
        }
    }

    suspend fun getPreferences(): UserPreferencesDto {
        val response = httpClient.get("profile/preferences")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("No se pudieron cargar tus preferencias ($raw)")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al cargar las preferencias")
        return json.decodeFromJsonElement(data)
    }

    suspend fun updatePreferences(notificationsEnabled: Boolean, publicLocationApprox: Boolean = true): UserPreferencesDto {
        val response = httpClient.put("profile/preferences") {
            setBody(buildJsonObject {
                put("notifications_enabled", notificationsEnabled)
                put("public_location_approx", publicLocationApprox)
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("No se pudieron actualizar tus preferencias: $raw")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al guardar las preferencias")
        return json.decodeFromJsonElement(data)
    }

    suspend fun getFaqs(category: String? = null): List<FaqDto> {
        val path = if (!category.isNullOrBlank()) "help/faqs?category=$category" else "help/faqs"
        return getData(path, "No se pudieron cargar las preguntas frecuentes")
    }

    private suspend inline fun <reified T> getData(path: String, errorMessage: String): List<T> {
        val response = httpClient.get(path)
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("$errorMessage ($raw)")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al cargar los datos")
        return json.decodeFromJsonElement(data)
    }
}
