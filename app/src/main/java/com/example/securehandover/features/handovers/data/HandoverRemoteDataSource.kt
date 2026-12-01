package com.example.securehandover.features.handovers.data

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import io.ktor.http.HttpHeaders
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject

@Serializable
data class HandoverListingDto(
    val id: String = "",
    val title: String = "",
    @SerialName("price_mxn") val priceMxn: Double = 0.0,
    @SerialName("location_zone") val locationZone: String? = null
)

@Serializable
data class HandoverParticipantDto(
    val id: String = "",
    @SerialName("visible_name") val visibleName: String = "",
    @SerialName("avatar_url") val avatarUrl: String? = null
)

@Serializable
data class HandoverDto(
    val id: String = "",
    @SerialName("handover_code") val handoverCode: String = "",
    @SerialName("current_step") val currentStep: Int = 1,
    val status: String = "active",
    @SerialName("public_meeting_point") val publicMeetingPoint: MeetingPointDto? = null,
    @SerialName("buyer_gps_verified") val buyerGpsVerified: Boolean = false,
    @SerialName("seller_gps_verified") val sellerGpsVerified: Boolean = false,
    @SerialName("created_at") val createdAt: String = "",
    @SerialName("completed_at") val completedAt: String? = null,
    val listing: HandoverListingDto? = null,
    val buyer: HandoverParticipantDto? = null,
    val seller: HandoverParticipantDto? = null
)

@Serializable
data class MeetingPointDto(
    val name: String = "",
    val lat: Double = 0.0,
    val lng: Double = 0.0
)

class HandoverRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json,
    @ApplicationContext private val context: Context
) {
    suspend fun list(status: String? = null): List<HandoverDto> {
        val response = httpClient.get("handovers")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) throw IllegalStateException(parseError(raw, "No se pudieron cargar tus traspasos"))
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta al cargar traspasos")
        val all = json.decodeFromJsonElement<List<HandoverDto>>(data)
        return if (status.isNullOrBlank()) all else all.filter { it.status == status }
    }

    suspend fun getById(id: String): HandoverDto {
        val response = httpClient.get("handovers/$id")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) throw IllegalStateException(parseError(raw, "No se pudo cargar el traspaso"))
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta")
        return json.decodeFromJsonElement(data)
    }

    suspend fun stepGps(id: String, latitude: Double, longitude: Double): JsonData {
        val response = httpClient.post("handovers/$id/step-1-gps") { setBody(buildJsonObject {
            put("latitude", latitude); put("longitude", longitude)
        }.toString()) }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo validar el GPS")
    }

    suspend fun stepInspection(id: String, passed: Boolean): JsonData {
        val response = httpClient.post("handovers/$id/step-2-inspection") { setBody(buildJsonObject { put("checklist_passed", passed) }.toString()) }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo registrar la inspección")
    }

    suspend fun uploadEvidencePhoto(id: String, bytes: ByteArray): String {
        val signedResponse = httpClient.post("handovers/$id/upload-urls") { setBody(buildJsonObject {
            put("file_type", "photo"); put("file_ext", "jpg")
        }.toString()) }
        val signedRaw = signedResponse.bodyAsText()
        if (!signedResponse.status.isSuccess()) throw IllegalStateException(parseError(signedRaw, "No se pudo preparar la evidencia"))
        val data = json.parseToJsonElement(signedRaw).jsonObject.getValue("data").jsonObject
        val path = data.getValue("path").toString().trim('"')
        val signedUrl = data.getValue("signed_url").toString().trim('"')
        val upload = httpClient.put(signedUrl) {
            headers.remove(HttpHeaders.ContentType); headers[HttpHeaders.ContentType] = "image/jpeg"; setBody(bytes)
        }
        if (!upload.status.isSuccess()) throw IllegalStateException("No se pudo subir la fotografía de evidencia")
        return path
    }

    suspend fun stepEvidence(id: String, photoPaths: List<String>): JsonData {
        val response = httpClient.post("handovers/$id/step-3-evidence") { setBody(buildJsonObject {
            put("photo_urls", buildJsonArray { photoPaths.forEach { add(JsonPrimitive(it)) } })
        }.toString()) }
        return jsonResult(response.bodyAsText(), response.status.value, "No se pudo registrar la evidencia")
    }

    suspend fun freeze(id: String, reason: String, evidenceUrls: List<String> = emptyList()) {
        val response = httpClient.post("handovers/$id/freeze-dispute") { setBody(buildJsonObject {
            put("reason", reason)
            if (evidenceUrls.isNotEmpty()) put("evidence_urls", buildJsonArray { evidenceUrls.forEach { add(JsonPrimitive(it)) } })
        }.toString()) }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) throw IllegalStateException(parseError(raw, "No se pudo congelar el traspaso"))
    }

    suspend fun completeWithVoice(id: String, audioBytes: ByteArray, durationSeconds: Double): JsonData {
        val signedResponse = httpClient.post("handovers/$id/upload-urls") { setBody(buildJsonObject {
            put("file_type", "audio"); put("file_ext", "m4a")
        }.toString()) }
        val signedRaw = signedResponse.bodyAsText()
        if (!signedResponse.status.isSuccess()) throw IllegalStateException(parseError(signedRaw, "No se pudo preparar la firma de voz"))
        val data = json.parseToJsonElement(signedRaw).jsonObject.getValue("data").jsonObject
        val path = data.getValue("path").toString().trim('"')
        val signedUrl = data.getValue("signed_url").toString().trim('"')
        val upload = httpClient.put(signedUrl) {
            headers.remove(HttpHeaders.ContentType); headers[HttpHeaders.ContentType] = "audio/mp4"; setBody(audioBytes)
        }
        if (!upload.status.isSuccess()) throw IllegalStateException("No se pudo subir la firma de voz")

        val response = httpClient.post("handovers/$id/step-4-voice-signature") { setBody(buildJsonObject {
            put("audio_url", path); put("duration_seconds", durationSeconds)
        }.toString()) }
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

    private fun jsonResult(raw: String, status: Int, fallback: String): JsonData {
        val root = runCatching { json.parseToJsonElement(raw).jsonObject }.getOrNull()
        if (status !in 200..299) throw IllegalStateException(parseError(raw, fallback))
        val data = root?.get("data")?.let { it.toString() } ?: "{}"
        return JsonData(data)
    }

    private fun parseError(raw: String, fallback: String): String = runCatching {
        val root = json.parseToJsonElement(raw).jsonObject
        root["error"]?.jsonObject?.get("message")?.toString()?.trim('"') ?: fallback
    }.getOrDefault(fallback)
}

@Serializable
data class JsonData(val raw: String)
