package com.example.securehandover.features.handovers.data.datasource

import com.example.securehandover.features.handovers.data.remote.dto.HandoverDto
import com.example.securehandover.features.handovers.data.remote.dto.OfferSummaryDto
import com.example.securehandover.features.handovers.data.remote.dto.RawStepResponseDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import javax.inject.Inject

class HandoverRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun list(status: String? = null): List<HandoverDto> {
        val response = httpClient.get("handovers")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudieron cargar tus traspasos"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al cargar traspasos")
        val all = json.decodeFromJsonElement<List<HandoverDto>>(data)
        return if (status.isNullOrBlank()) all else all.filter { it.status == status }
    }

    suspend fun getById(id: String): HandoverDto {
        val response = httpClient.get("handovers/$id")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo cargar el traspaso"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta")
        return json.decodeFromJsonElement(data)
    }

    suspend fun listOffers(): List<OfferSummaryDto> {
        val response = httpClient.get("offers")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudieron cargar tus ofertas"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: return emptyList()
        return json.decodeFromJsonElement(data)
    }

    suspend fun acceptOffer(offerId: String): String {
        val response = httpClient.patch("offers/$offerId/accept")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo aceptar la oferta"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]?.jsonObject
        return data?.get("handover_id")?.jsonPrimitive?.content.orEmpty()
    }

    suspend fun rejectOffer(offerId: String) {
        val response = httpClient.patch("offers/$offerId/reject")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo rechazar la oferta"))
        }
    }

    suspend fun stepGps(id: String, latitude: Double, longitude: Double): RawStepResponseDto {
        val response = httpClient.post("handovers/$id/step-1-gps") {
            setBody(buildJsonObject {
                put("latitude", latitude)
                put("longitude", longitude)
            }.toString())
        }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo validar el GPS")
    }

    suspend fun stepInspection(id: String, passed: Boolean): RawStepResponseDto {
        val response = httpClient.post("handovers/$id/step-2-inspection") {
            setBody(buildJsonObject { put("checklist_passed", passed) }.toString())
        }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo registrar la inspección")
    }

    suspend fun uploadEvidencePhoto(id: String, bytes: ByteArray): String {
        val signedResponse = httpClient.post("handovers/$id/upload-urls") {
            setBody(buildJsonObject {
                put("file_type", "photo")
                put("file_ext", "jpg")
            }.toString())
        }
        val signedRaw = signedResponse.bodyAsText()
        if (!signedResponse.status.isSuccess()) {
            throw IllegalStateException(parseError(signedRaw, "No se pudo preparar la evidencia"))
        }
        val data = json.parseToJsonElement(signedRaw).jsonObject.getValue("data").jsonObject
        val path = data.getValue("path").jsonPrimitive.content
        val signedUrl = data.getValue("signed_url").jsonPrimitive.content
        val upload = httpClient.put(signedUrl) {
            headers.remove(HttpHeaders.ContentType)
            headers[HttpHeaders.ContentType] = "image/jpeg"
            setBody(bytes)
        }
        if (!upload.status.isSuccess()) {
            throw IllegalStateException("No se pudo subir la fotografía de evidencia")
        }
        return path
    }

    suspend fun stepEvidence(id: String, photoPaths: List<String>): RawStepResponseDto {
        val response = httpClient.post("handovers/$id/step-3-evidence") {
            setBody(buildJsonObject {
                put("photo_urls", buildJsonArray { photoPaths.forEach { add(JsonPrimitive(it)) } })
            }.toString())
        }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo registrar la evidencia")
    }

    suspend fun freeze(id: String, reason: String, evidenceUrls: List<String> = emptyList()) {
        val response = httpClient.post("handovers/$id/freeze-dispute") {
            setBody(buildJsonObject {
                put("reason", reason)
                if (evidenceUrls.isNotEmpty()) {
                    put("evidence_urls", buildJsonArray { evidenceUrls.forEach { add(JsonPrimitive(it)) } })
                }
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo congelar el traspaso"))
        }
    }

    suspend fun completeWithVoice(id: String, audioBytes: ByteArray, durationSeconds: Double): RawStepResponseDto {
        val signedResponse = httpClient.post("handovers/$id/upload-urls") {
            setBody(buildJsonObject {
                put("file_type", "audio")
                put("file_ext", "m4a")
            }.toString())
        }
        val signedRaw = signedResponse.bodyAsText()
        if (!signedResponse.status.isSuccess()) {
            throw IllegalStateException(parseError(signedRaw, "No se pudo preparar la firma de voz"))
        }
        val data = json.parseToJsonElement(signedRaw).jsonObject.getValue("data").jsonObject
        val path = data.getValue("path").jsonPrimitive.content
        val signedUrl = data.getValue("signed_url").jsonPrimitive.content
        val upload = httpClient.put(signedUrl) {
            headers.remove(HttpHeaders.ContentType)
            headers[HttpHeaders.ContentType] = "audio/mp4"
            setBody(audioBytes)
        }
        if (!upload.status.isSuccess()) {
            throw IllegalStateException("No se pudo subir la firma de voz")
        }

        val response = httpClient.post("handovers/$id/step-4-voice-signature") {
            setBody(buildJsonObject {
                put("audio_url", path)
                put("duration_seconds", durationSeconds)
            }.toString())
        }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo finalizar el traspaso")
    }

    suspend fun submitReview(id: String, rating: Int, comment: String? = null) {
        val response = httpClient.post("handovers/$id/review") {
            setBody(buildJsonObject {
                put("rating", rating)
                comment?.takeIf { it.isNotBlank() }?.let { put("comment", it) }
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo enviar la reseña"))
        }
    }

    private fun jsonResult(raw: String, status: Int, fallback: String): RawStepResponseDto {
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull()
        if (status !in 200..299) throw IllegalStateException(parseError(raw, fallback))
        val data = root?.get("data")?.toString() ?: "{}"
        return RawStepResponseDto(data)
    }

    private fun parseError(raw: String, fallback: String): String = runCatching {
        val root = json.parseToJsonElement(raw).jsonObject
        root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content ?: fallback
    }.getOrDefault(fallback)
}