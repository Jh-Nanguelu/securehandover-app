package com.example.securehandover.features.profile.data.datasource

import com.example.securehandover.features.profile.data.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.request.*
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.*
import javax.inject.Inject

class ProfileRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun getProfile(): ProfileDto =
        getObject("profile", "No se pudo cargar el perfil")

    suspend fun getIdentityStatus(): IdentityStatusDto {
        val response = httpClient.get("identity/status")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("No se pudo consultar el estado de identidad ($raw)")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]?.jsonObject
            ?: return IdentityStatusDto()

        val statusStr = data["status"]?.jsonPrimitive?.contentOrNull
            ?: data["verification_status"]?.jsonPrimitive?.contentOrNull
            ?: "unsubmitted"

        val verifiedFlag = data["is_identity_verified"]?.jsonPrimitive?.booleanOrNull
            ?: data["is_verified"]?.jsonPrimitive?.booleanOrNull
            ?: data["verified"]?.jsonPrimitive?.booleanOrNull
            ?: (statusStr.equals("verified", ignoreCase = true) ||
                    statusStr.equals("approved", ignoreCase = true))

        return IdentityStatusDto(
            isIdentityVerified = verifiedFlag,
            status = if (verifiedFlag) "verified" else statusStr
        )
    }

    suspend fun updateProfile(
        visibleName: String?,
        fullName: String?,
        phone: String?,
        locationZone: String?
    ): ProfileDto {
        val response = httpClient.patch("profile") {
            setBody(buildJsonObject {
                visibleName?.takeIf { it.isNotBlank() }?.let { put("visible_name", it) }
                fullName?.takeIf { it.isNotBlank() }?.let { put("full_name", it) }
                phone?.takeIf { it.isNotBlank() }?.let { put("phone", it) }
                locationZone?.takeIf { it.isNotBlank() }?.let { put("location_zone", it) }
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("No se pudo actualizar el perfil: $raw")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al actualizar el perfil")
        return json.decodeFromJsonElement(data)
    }

    suspend fun getCertificates(): List<DigitalCertificateDto> =
        getList("certificates", "No se pudieron cargar tus actas digitales")

    suspend fun getPaymentMethods(): List<PaymentMethodDto> =
        getList("profile/payment-methods", "No se pudieron cargar tus métodos de pago")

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

    suspend fun getPreferences(): UserPreferencesDto =
        getObject("profile/preferences", "No se pudieron cargar tus preferencias")

    suspend fun updatePreferences(
        notificationsEnabled: Boolean,
        publicLocationApprox: Boolean = true
    ): UserPreferencesDto {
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
        return getList(path, "No se pudieron cargar las preguntas frecuentes")
    }

    private suspend inline fun <reified T> getObject(path: String, errorMessage: String): T {
        val response = httpClient.get(path)
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("$errorMessage ($raw)")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta en $path")
        return json.decodeFromJsonElement(data)
    }

    private suspend inline fun <reified T> getList(path: String, errorMessage: String): List<T> {
        val response = httpClient.get(path)
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException("$errorMessage ($raw)")
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta en $path")
        return json.decodeFromJsonElement(data)
    }
}