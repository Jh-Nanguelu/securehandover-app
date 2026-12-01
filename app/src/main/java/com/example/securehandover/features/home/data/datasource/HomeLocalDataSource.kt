package com.example.securehandover.features.home.data.datasource

import android.content.Context
import android.content.SharedPreferences
import android.util.Base64
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import dagger.hilt.android.qualifiers.ApplicationContext
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HomeLocalDataSource @Inject constructor(
    @ApplicationContext context: Context,
    private val authLocalDataSource: AuthLocalDataSource
) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("secure_handover_home_prefs", Context.MODE_PRIVATE)

    private suspend fun currentUserFavoritesKey(): String {
        val userId = authLocalDataSource.getUser()?.id?.takeIf { it.isNotBlank() }
            ?: extractUserIdFromJwt(authLocalDataSource.getAccessToken())
            ?: "guest"
        return "favorites_$userId"
    }

    private fun extractUserIdFromJwt(token: String?): String? {
        if (token.isNullOrBlank()) return null
        return runCatching {
            val parts = token.split(".")
            if (parts.size < 2) return null
            val payloadBytes = Base64.decode(
                parts[1],
                Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP
            )
            JSONObject(String(payloadBytes, Charsets.UTF_8))
                .optString("sub")
                .takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    suspend fun getUserFavoriteIds(): Set<String> {
        return prefs.getStringSet(currentUserFavoritesKey(), emptySet())?.toSet() ?: emptySet()
    }

    suspend fun isFavorite(listingId: String): Boolean {
        return getUserFavoriteIds().contains(listingId)
    }

    suspend fun toggleFavorite(listingId: String): Boolean {
        val key = currentUserFavoritesKey()
        val current = getUserFavoriteIds().toMutableSet()
        val added = if (current.contains(listingId)) {
            current.remove(listingId)
            false
        } else {
            current.add(listingId)
            true
        }
        prefs.edit().putStringSet(key, current).apply()
        return added
    }

    fun saveLocation(zone: String, lat: Double, lng: Double) {
        prefs.edit()
            .putString("cached_location_zone", zone)
            .putString("cached_location_lat", lat.toString())
            .putString("cached_location_lng", lng.toString())
            .apply()
    }

    fun saveLocationZoneOnly(zone: String) {
        prefs.edit().putString("cached_location_zone", zone).apply()
    }

    fun getSavedLocationZone(): String? {
        return prefs.getString("cached_location_zone", null)
    }

    fun getSavedLocationCoords(): Pair<Double, Double>? {
        val lat = prefs.getString("cached_location_lat", null)?.toDoubleOrNull() ?: return null
        val lng = prefs.getString("cached_location_lng", null)?.toDoubleOrNull() ?: return null
        return lat to lng
    }
}