package com.example.securehandover.features.listing.data.datasource

import android.content.Context
import android.net.Uri
import dagger.hilt.android.qualifiers.ApplicationContext
import com.example.securehandover.features.auth.data.datasource.AuthRemoteDataSource
import com.example.securehandover.features.home.data.model.ListingDto
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.patch
import io.ktor.client.request.put
import io.ktor.client.request.header
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.isSuccess
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.put
import javax.inject.Inject

class ListingRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val authRemoteDataSource: AuthRemoteDataSource,
    private val json: Json,
    @ApplicationContext private val context: Context
) {
    suspend fun getMyListings(): List<ListingDto> {
        authRemoteDataSource.ensureProfileSynced()
        val response = httpClient.get("listings/my-listings")
        val rawJson = response.bodyAsText()
        if (!response.status.isSuccess()) {
            throw Exception("No se pudieron cargar tus publicaciones")
        }
        val data = json.parseToJsonElement(rawJson).jsonObject["data"]
            ?: throw Exception("Respuesta incompleta al cargar tus publicaciones")
        return json.decodeFromJsonElement(data)
    }

    suspend fun updateListingStatus(id: String, status: String) {
        val response = httpClient.patch("listings/$id") {
            setBody(buildJsonObject { put("status", status) }.toString())
        }
        if (!response.status.isSuccess()) {
            throw Exception("No se pudo actualizar el estado de la publicación")
        }
    }

    suspend fun createListing(
        title: String,
        category: String,
        condition: String,
        description: String,
        priceMxn: Double,
        locationZone: String,
        status: String,
        imageUrls: List<String> = emptyList(),
        photoUris: List<Uri> = emptyList()
    ): ListingDto {
        // Ensure user profile exists in Supabase PostgreSQL database
        authRemoteDataSource.ensureProfileSynced()
        val uploadedImageUrls = imageUrls + uploadPhotos(photoUris)

        val payload = buildJsonObject {
            put("title", title)
            put("category", category)
            put("condition", condition)
            put("description", description)
            put("price_mxn", priceMxn.toInt())
            put("location_zone", locationZone)
            put("status", status)
            if (uploadedImageUrls.isNotEmpty()) {
                put("image_urls", buildJsonArray { uploadedImageUrls.forEach { add(it) } })
            }
        }

        val response = httpClient.post("listings") {
            setBody(payload.toString())
        }

        val rawJson = response.bodyAsText()
        if (!response.status.isSuccess()) {
            val root = try { json.parseToJsonElement(rawJson).jsonObject } catch (_: Exception) { null }
            val errObj = root?.get("error")?.jsonObject
            var errMsg = errObj?.get("message")?.jsonPrimitive?.contentOrNull
                ?: root?.get("message")?.jsonPrimitive?.contentOrNull
                ?: "No se pudo crear la publicación"

            val detailsElem = errObj?.get("details")
            val detailsMsg = try {
                detailsElem?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
                    ?: detailsElem?.jsonPrimitive?.contentOrNull
            } catch (_: Exception) {
                null
            }

            if (!detailsMsg.isNullOrBlank()) {
                errMsg = "$errMsg: $detailsMsg"
            }

            throw Exception(errMsg)
        }

        val root = json.parseToJsonElement(rawJson).jsonObject
        val dataElement = root["data"] ?: root
        return json.decodeFromJsonElement(dataElement)
    }

    private suspend fun uploadPhotos(photoUris: List<Uri>): List<String> {
        return photoUris.map { uri ->
            val mimeType = context.contentResolver.getType(uri) ?: "image/jpeg"
            val extension = when (mimeType.lowercase()) {
                "image/jpeg", "image/jpg" -> "jpg"
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> throw IllegalArgumentException("Formato de imagen no compatible")
            }
            val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                ?: throw IllegalStateException("No se pudo leer una de las fotos seleccionadas")

            val signedResponse = httpClient.post("listings/upload-urls") {
                setBody(buildJsonObject {
                    put("count", 1)
                    put("file_ext", extension)
                }.toString())
            }
            val signedBody = signedResponse.bodyAsText()
            if (!signedResponse.status.isSuccess()) {
                throw Exception("No se pudo preparar la subida de las fotos")
            }
            val upload = json.parseToJsonElement(signedBody).jsonObject
                .getValue("data").jsonObject
                .getValue("uploads").jsonArray.first().jsonObject
            val signedUrl = upload["signed_url"]?.jsonPrimitive?.contentOrNull
                ?: throw Exception("El servidor no devolvió una URL de subida")
            val publicUrl = upload["public_url"]?.jsonPrimitive?.contentOrNull
                ?: throw Exception("El servidor no devolvió la URL pública de la foto")

            val uploadResponse = httpClient.put(signedUrl) {
                headers.remove(HttpHeaders.ContentType)
                header(HttpHeaders.ContentType, mimeType)
                setBody(bytes)
            }
            if (!uploadResponse.status.isSuccess()) {
                throw Exception("No se pudo subir una de las fotos")
            }
            publicUrl
        }
    }
}
