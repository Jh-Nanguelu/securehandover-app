package com.example.securehandover.core.components.inputs

import android.content.Context
import android.location.Address
import android.location.Geocoder
import android.os.Build
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.core.ui.util.CurrentLocationButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

@Composable
fun LocationZoneField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Ubicación aproximada",
    placeholder: String = "Escribe tu colonia, municipio o ciudad",
    helperText: String = "No publiques tu domicilio exacto."
) {
    val context = LocalContext.current
    var suggestions by remember { mutableStateOf<List<String>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }

    LaunchedEffect(value) {
        val query = value.trim()
        if (query.length < 3) {
            suggestions = emptyList()
            isSearching = false
            return@LaunchedEffect
        }

        delay(400) // Debounce para no saturar consultas mientras escribe
        isSearching = true
        suggestions = searchZoneSuggestions(context, query)
        isSearching = false
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )
            if (isSearching) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    color = ActionGreen,
                    strokeWidth = 2.dp
                )
            }
        }

        AppTextField(
            value = value,
            onValueChange = onValueChange,
            label = "",
            placeholder = placeholder
        )

        if (suggestions.isNotEmpty()) {
            Text(
                text = "Sugerencias de Maps:",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = SecondaryText
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(
                    items = suggestions,
                    key = { it }
                ) { suggestion ->
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Resume)
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(8.dp))
                            .clickable {
                                onValueChange(suggestion)
                                suggestions = emptyList()
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = suggestion,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            color = ActionGreen
                        )
                    }
                }
            }
        }

        CurrentLocationButton(
            onLocationResolved = { resolved ->
                onValueChange(resolved)
                suggestions = emptyList()
            }
        )

        Text(
            text = helperText,
            fontSize = 11.sp,
            fontWeight = FontWeight.Normal,
            color = SecondaryText
        )
    }
}

private suspend fun searchZoneSuggestions(
    context: Context,
    query: String
): List<String> = withContext(Dispatchers.IO) {
    if (!Geocoder.isPresent()) return@withContext emptyList()
    try {
        val geocoder = Geocoder(context, Locale("es", "MX"))
        val addresses: List<Address> = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                geocoder.getFromLocationName(query, 5) { list ->
                    if (cont.isActive) cont.resume(list)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            geocoder.getFromLocationName(query, 5).orEmpty()
        }

        addresses.mapNotNull { addr ->
            val zone = addr.subLocality ?: addr.thoroughfare ?: addr.featureName
            val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
            when {
                !zone.isNullOrBlank() && !city.isNullOrBlank() && !zone.equals(city, ignoreCase = true) ->
                    "$zone, $city"
                !city.isNullOrBlank() && !addr.adminArea.isNullOrBlank() && !city.equals(addr.adminArea, ignoreCase = true) ->
                    "$city, ${addr.adminArea}"
                !city.isNullOrBlank() -> city
                else -> addr.getAddressLine(0)
            }
        }.distinct()
    } catch (_: Exception) {
        emptyList()
    }
}