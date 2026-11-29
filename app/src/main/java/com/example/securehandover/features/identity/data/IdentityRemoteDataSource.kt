package com.example.securehandover.features.identity.data

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.contentOrNull
import javax.inject.Inject

class IdentityRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val json: Json
) {
    suspend fun submit(
        front: ByteArray,
        back: ByteArray,
        selfie: ByteArray,
        curp: String?
    ) {
        val signedResponse = httpClient.post("identity/upload-urls") {
            setBody(buildJsonObject {
                put("id_type", "INE")
                put("file_ext", "jpg")
            }.toString())
        }
        val signedRaw = signedResponse.bodyAsText()
        if (!signedResponse.status.isSuccess()) throw IllegalStateException("No se pudieron preparar los documentos")

        val uploads = json.parseToJsonElement(signedRaw).jsonObject
            .getValue("data").jsonObject.getValue("uploads").jsonObject

        suspend fun upload(name: String, bytes: ByteArray): String {
            val item = uploads.getValue(name).jsonObject
            val signedUrl = item.getValue("signed_url").jsonPrimitive.content
            val path = item.getValue("path").jsonPrimitive.content
            val response = httpClient.put(signedUrl) {
                headers.remove(HttpHeaders.ContentType)
                headers[HttpHeaders.ContentType] = "image/jpeg"
                setBody(bytes)
            }
            if (!response.status.isSuccess()) throw IllegalStateException("No se pudo subir el documento $name")
            return path
        }

        val frontPath = upload("front", front)
        val backPath = upload("back", back)
        val selfiePath = upload("selfie", selfie)

        val submitResponse = httpClient.post("identity/submit") {
            setBody(buildJsonObject {
                put("id_type", "INE")
                curp?.takeIf { it.isNotBlank() }?.let { put("curp", it.uppercase()) }
                put("front_path", frontPath)
                put("back_path", backPath)
                put("selfie_path", selfiePath)
            }.toString())
        }
        val submitRaw = submitResponse.bodyAsText()
        if (!submitResponse.status.isSuccess()) throw IllegalStateException(
            json.parseToJsonElement(submitRaw).jsonObject["error"]?.jsonObject
                ?.get("message")?.jsonPrimitive?.contentOrNull
                ?: "No se pudo enviar la solicitud de verificación"
        )
    }
}
