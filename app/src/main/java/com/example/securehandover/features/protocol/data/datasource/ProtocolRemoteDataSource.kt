package com.example.securehandover.features.protocol.data.datasource

import com.example.securehandover.features.protocol.data.dto.DigitalCertificateDto
import com.example.securehandover.features.protocol.data.dto.ProtocolHandoverDto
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

class ProtocolRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun getHandover(handoverId: String): ProtocolHandoverDto {
        val response = httpClient.get("handovers/$handoverId")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo cargar el traspaso"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Respuesta incompleta")
        return json.decodeFromJsonElement<ProtocolHandoverDto>(data)
    }

    suspend fun updateMeetingPoint(
        handoverId: String,
        name: String,
        lat: Double,
        lng: Double,
        scheduledAt: String?
    ) {
        val response = httpClient.patch("handovers/$handoverId/meeting-point") {
            setBody(buildJsonObject {
                put("name", name)
                put("lat", lat)
                put("lng", lng)
                scheduledAt?.takeIf { it.isNotBlank() }?.let { put("scheduled_at", it) }
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo actualizar la cita"))
        }
    }

    suspend fun stepGps(handoverId: String, latitude: Double, longitude: Double): Boolean {
        val response = httpClient.post("handovers/$handoverId/step-1-gps") {
            setBody(buildJsonObject {
                put("latitude", latitude)
                put("longitude", longitude)
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo validar el GPS"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]?.jsonObject
            ?: return false

        val withinSafeZone = data["within_safe_zone"]?.jsonPrimitive?.content?.toBooleanStrictOrNull()
        val distanceMeters = data["distance_meters"]?.jsonPrimitive?.content?.toDoubleOrNull()?.toInt()
        val allowedRadius = data["allowed_radius_meters"]?.jsonPrimitive?.content?.toIntOrNull()

        if (withinSafeZone == false) {
            val distText = distanceMeters?.let { " Estás a $it m" } ?: ""
            val maxText = allowedRadius?.let { " (máximo permitido: $it m)" } ?: ""
            throw IllegalStateException("Fuera del punto de encuentro.$distText$maxText.")
        }

        return data["both_arrived"]?.jsonPrimitive?.content?.toBooleanStrictOrNull() ?: false
    }

    suspend fun stepVerifyQr(handoverId: String, qrCode: String) {
        val response = httpClient.post("handovers/$handoverId/step-2-verify-qr") {
            setBody(buildJsonObject {
                put("qr_code", qrCode)
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "Código QR inválido"))
        }
    }

    suspend fun stepInspection(handoverId: String, passed: Boolean): Pair<String?, String?> {
        val response = httpClient.post("handovers/$handoverId/step-2-inspection") {
            setBody(buildJsonObject { put("checklist_passed", passed) }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo registrar la inspección"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]?.jsonObject
        val pin = data?.get("handover_pin")?.jsonPrimitive?.content
        val qrPayload = data?.get("qr_payload")?.jsonPrimitive?.content
        return pin to qrPayload
    }

    suspend fun uploadSignedFile(
        handoverId: String,
        fileType: String,
        fileExt: String,
        contentType: String,
        bytes: ByteArray
    ): String {
        val signedResponse = httpClient.post("handovers/$handoverId/upload-urls") {
            setBody(buildJsonObject {
                put("file_type", fileType)
                put("file_ext", fileExt)
            }.toString())
        }
        val signedRaw = signedResponse.bodyAsText()
        if (!signedResponse.status.isSuccess()) {
            throw IllegalStateException(parseError(signedRaw, "No se pudo preparar la subida"))
        }
        val data = json.parseToJsonElement(signedRaw).jsonObject.getValue("data").jsonObject
        val path = data.getValue("path").jsonPrimitive.content
        val signedUrl = data.getValue("signed_url").jsonPrimitive.content

        val upload = httpClient.put(signedUrl) {
            headers.remove(HttpHeaders.ContentType)
            headers[HttpHeaders.ContentType] = contentType
            setBody(bytes)
        }
        if (!upload.status.isSuccess()) {
            throw IllegalStateException("No se pudo subir el archivo de evidencia")
        }
        return path
    }

    suspend fun stepEvidence(handoverId: String, photoPaths: List<String>) {
        val response = httpClient.post("handovers/$handoverId/step-3-evidence") {
            setBody(buildJsonObject {
                put("photo_urls", buildJsonArray { photoPaths.forEach { add(JsonPrimitive(it)) } })
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo registrar la evidencia fotográfica"))
        }
    }

    suspend fun stepVoiceSignature(
        handoverId: String,
        audioPath: String,
        durationSeconds: Double,
        dynamicCode: String? = null,
        spokenTranscript: String? = null
    ) {
        val response = httpClient.post("handovers/$handoverId/step-4-voice-signature") {
            setBody(buildJsonObject {
                put("audio_url", audioPath)
                put("duration_seconds", durationSeconds)
                dynamicCode?.takeIf { it.isNotBlank() }?.let { put("dynamic_code", it) }
                spokenTranscript?.takeIf { it.isNotBlank() }?.let { put("spoken_transcript", it) }
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo finalizar el traspaso"))
        }
    }

    suspend fun freezeHandover(handoverId: String, reason: String) {
        val response = httpClient.post("handovers/$handoverId/freeze-dispute") {
            setBody(buildJsonObject { put("reason", reason) }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo congelar el traspaso"))
        }
    }

    suspend fun getCertificate(handoverId: String): DigitalCertificateDto {
        val response = httpClient.get("certificates/$handoverId")
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo cargar el acta digital"))
        }
        val data = json.parseToJsonElement(raw).jsonObject["data"]
            ?: throw IllegalStateException("Acta digital no disponible")
        return json.decodeFromJsonElement(data)
    }

    suspend fun submitReview(handoverId: String, rating: Int, comment: String?) {
        val response = httpClient.post("handovers/$handoverId/review") {
            setBody(buildJsonObject {
                put("rating", rating)
                comment?.takeIf { it.isNotBlank() }?.let { put("comment", it) }
            }.toString())
        }
        val raw = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw IllegalStateException(parseError(raw, "No se pudo guardar la calificación"))
        }
    }

    private fun parseError(raw: String, fallback: String): String = runCatching {
        val root = json.parseToJsonElement(raw).jsonObject
        root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.content ?: fallback
    }.getOrDefault(fallback)
}