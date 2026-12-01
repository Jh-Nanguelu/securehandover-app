package com.example.securehandover.features.auth.data.datasource

import com.example.securehandover.BuildConfig
import com.example.securehandover.features.auth.data.model.AuthDto
import com.example.securehandover.features.auth.data.model.ProfileDto
import com.example.securehandover.features.auth.data.model.AuthEntity
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.OtpType
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.providers.Google
import io.ktor.client.HttpClient
import io.ktor.client.request.get
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.isSuccess
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import javax.inject.Inject

class AuthRemoteDataSource @Inject constructor(
    private val httpClient: HttpClient,
    private val localDataSource: AuthLocalDataSource,
    private val json: Json,
    private val supabaseClient: SupabaseClient
) {
    private fun extractErrorMessage(rawBody: String, fallback: String): String {
        return try {
            val root = json.parseToJsonElement(rawBody).jsonObject
            val errObj = root["error"]?.jsonObject
            val errCode = errObj?.get("code")?.jsonPrimitive?.contentOrNull
            val errMsg = errObj?.get("message")?.jsonPrimitive?.contentOrNull
                ?: root["message"]?.jsonPrimitive?.contentOrNull
                ?: fallback
            if (!errCode.isNullOrBlank()) {
                "$errMsg ($errCode)"
            } else {
                errMsg
            }
        } catch (_: Exception) {
            fallback
        }
    }

    suspend fun ensureProfileSynced() {
        try {
            val response = httpClient.get("auth/me")
            if (!response.status.isSuccess()) {
                httpClient.post("auth/sync")
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun signIn(emailInput: String, passwordInput: String): AuthDto {
        supabaseClient.auth.signInWith(Email) {
            email = emailInput
            password = passwordInput
        }
        return persistCurrentSession(emailInput)
    }

    suspend fun signUp(usernameInput: String, emailInput: String, passwordInput: String): AuthDto {
        val result = supabaseClient.auth.signUpWith(Email) {
            email = emailInput
            password = passwordInput
            data = buildJsonObject {
                put("full_name", usernameInput)
                put("visible_name", usernameInput)
            }
        }
        return if (supabaseClient.auth.currentSessionOrNull() != null) {
            persistCurrentSession(emailInput, usernameInput)
        } else {
            AuthDto(id = result?.id.orEmpty(), username = usernameInput, email = emailInput)
        }
    }

    suspend fun verifyOtp(emailInput: String, codeInput: String): AuthDto {
        supabaseClient.auth.verifyEmailOtp(OtpType.Email.EMAIL, emailInput, codeInput)
        return persistCurrentSession(emailInput)
    }

    private suspend fun persistCurrentSession(emailFallback: String, nameFallback: String? = null): AuthDto {
        val user = supabaseClient.auth.currentUserOrNull()
            ?: throw IllegalStateException("Supabase no devolvió el usuario de la sesión")
        val session = supabaseClient.auth.currentSessionOrNull()
            ?: throw IllegalStateException("Supabase no devolvió una sesión activa")
        localDataSource.saveTokens(session.accessToken, session.refreshToken)

        val username = user.userMetadata?.get("visible_name")?.jsonPrimitive?.contentOrNull
            ?: user.userMetadata?.get("full_name")?.jsonPrimitive?.contentOrNull
            ?: user.userMetadata?.get("username")?.jsonPrimitive?.contentOrNull
            ?: nameFallback
            ?: user.email?.substringBefore("@")
            ?: ""
        val email = user.email ?: emailFallback
        localDataSource.saveUser(AuthEntity(user.id, username, email))
        ensureProfileSynced()
        return AuthDto(user.id, username, email)
    }

    suspend fun signInWithGoogle() {
        val redirectUrl = BuildConfig.SUPABASE_REDIRECT_URL
        supabaseClient.auth.signInWith(Google, redirectUrl = redirectUrl)
    }

    suspend fun logout() {
        try {
            supabaseClient.auth.signOut()
        } catch (e: Exception) {
            e.printStackTrace()
        } finally {
            localDataSource.clearSession()
        }
    }

    suspend fun getCurrentUserOrNull(): AuthDto? {
        val localUser = localDataSource.getUser() ?: return null
        val token = localDataSource.getAccessToken() ?: return null
        if (token.isBlank()) return null

        return AuthDto(
            id = localUser.id,
            username = localUser.username.ifBlank { null },
            email = localUser.email
        )
    }

    suspend fun getProfile(userId: String = "", email: String = ""): ProfileDto? {
        return try {
            ensureProfileSynced()
            val response = httpClient.get("profile")
            if (!response.status.isSuccess()) return null
            val raw = response.bodyAsText()
            val root = json.parseToJsonElement(raw).jsonObject
            val dataElement = root["data"] ?: root["profile"] ?: root
            json.decodeFromJsonElement<ProfileDto>(dataElement)
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun getIdentityStatus(): Pair<Boolean, String> {
        val response = httpClient.get("identity/status")
        if (!response.status.isSuccess()) {
            throw Exception(extractErrorMessage(response.bodyAsText(), "No se pudo consultar la verificación de identidad"))
        }
        val data = json.parseToJsonElement(response.bodyAsText()).jsonObject["data"]?.jsonObject
            ?: throw Exception("Respuesta incompleta al consultar la identidad")
        val isVerified = data["is_verified"]?.jsonPrimitive?.booleanOrNull ?: false
        val status = data["status"]?.jsonPrimitive?.contentOrNull ?: "unsubmitted"
        return isVerified to status
    }

    suspend fun upsertProfile(userId: String = "", email: String = "", username: String, phone: String = "", locationZone: String = "") {
        val payload = buildJsonObject {
            if (username.isNotBlank()) {
                put("full_name", username)
                put("visible_name", username)
            }
            if (phone.isNotBlank()) put("phone", phone)
            if (locationZone.isNotBlank()) put("location_zone", locationZone)
        }
        val response = httpClient.patch("profile") {
            setBody(payload.toString())
        }
        if (!response.status.isSuccess()) {
            val raw = response.bodyAsText()
            throw Exception(extractErrorMessage(raw, "Error al actualizar perfil"))
        }
    }
}
