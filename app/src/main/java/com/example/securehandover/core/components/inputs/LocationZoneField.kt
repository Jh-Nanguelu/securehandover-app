package com.example.securehandover.core.components.inputs

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.view.MotionEvent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.securehandover.R
import com.example.securehandover.core.ui.map.AppTileSources
import com.example.securehandover.core.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.util.Locale

data class ZonePlaceSuggestion(
    val fullLabel: String,
    val shortLabel: String,
    val lat: Double,
    val lng: Double
)

private suspend fun searchZonesOsm(query: String): List<ZonePlaceSuggestion> =
    withContext(Dispatchers.IO) {
        runCatching {
            val enrichedQuery = if (query.contains("chiapas", ignoreCase = true) ||
                query.contains("tuxtla", ignoreCase = true)
            ) {
                query
            } else {
                "$query, Tuxtla Gutiérrez, Chiapas, Mexico"
            }
            val encoded = URLEncoder.encode(enrichedQuery, "UTF-8")
            val url = URL(
                "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=5&addressdetails=1"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "SecureHandoverApp/1.0")
                connectTimeout = 5000
                readTimeout = 5000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(body)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val displayName = obj.getString("display_name")
                val address = obj.optJSONObject("address")
                val suburb = address?.optString("suburb")
                    ?.takeIf { it.isNotBlank() }
                    ?: address?.optString("neighbourhood")?.takeIf { it.isNotBlank() }
                    ?: address?.optString("road")?.takeIf { it.isNotBlank() }
                    ?: displayName.substringBefore(",").trim()
                val city = address?.optString("city")
                    ?.takeIf { it.isNotBlank() }
                    ?: address?.optString("town")?.takeIf { it.isNotBlank() }
                    ?: "Tuxtla Gutiérrez"

                ZonePlaceSuggestion(
                    fullLabel = displayName,
                    shortLabel = "$suburb, $city",
                    lat = obj.getDouble("lat"),
                    lng = obj.getDouble("lon")
                )
            }
        }.getOrDefault(emptyList())
    }

private suspend fun reverseGeocodeOsm(lat: Double, lng: Double): String? =
    withContext(Dispatchers.IO) {
        runCatching {
            val url = URL(
                String.format(
                    Locale.US,
                    "https://nominatim.openstreetmap.org/reverse?lat=%.6f&lon=%.6f&format=json&addressdetails=1",
                    lat,
                    lng
                )
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "SecureHandoverApp/1.0")
                connectTimeout = 5000
                readTimeout = 5000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val obj = JSONObject(body)
            val address = obj.optJSONObject("address")
            val suburb = address?.optString("suburb")
                ?.takeIf { it.isNotBlank() }
                ?: address?.optString("neighbourhood")?.takeIf { it.isNotBlank() }
                ?: address?.optString("road")?.takeIf { it.isNotBlank() }
            val city = address?.optString("city")
                ?.takeIf { it.isNotBlank() }
                ?: address?.optString("town")?.takeIf { it.isNotBlank() }
                ?: "Tuxtla Gutiérrez"

            if (!suburb.isNullOrBlank()) "$suburb, $city" else obj.optString("display_name").take(60)
        }.getOrNull()
    }

@SuppressLint("ClickableViewAccessibility")
@Composable
fun LocationZoneField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String = "Ubicación aproximada",
    placeholder: String = "Ej. La Misión, Tuxtla Gutiérrez",
    helperText: String = "Escribe tu colonia y presiona Buscar, o toca el mapa para fijar la zona.",
    showMapPreview: Boolean = true,
    onCoordinatesChanged: (lat: Double, lng: Double) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    remember {
        true
    }

    var pinLat by remember { mutableDoubleStateOf(16.7516) }
    var pinLng by remember { mutableDoubleStateOf(-93.1030) }
    var suggestions by remember { mutableStateOf<List<ZonePlaceSuggestion>>(emptyList()) }
    var isSearching by remember { mutableStateOf(false) }
    var helperMessage by remember(helperText) { mutableStateOf(helperText) }

    fun resolveCurrentGps() {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: Location? = null
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            if (!manager.isProviderEnabled(provider)) continue
            val candidate = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            if (candidate != null && (best == null || candidate.time > best.time)) {
                best = candidate
            }
        }
        if (best == null) {
            helperMessage = "Activa el GPS para detectar tu colonia actual."
            return
        }
        pinLat = best.latitude
        pinLng = best.longitude
        onCoordinatesChanged(pinLat, pinLng)
        scope.launch {
            isSearching = true
            val resolvedName = reverseGeocodeOsm(pinLat, pinLng)
            if (!resolvedName.isNullOrBlank()) {
                onValueChange(resolvedName)
                helperMessage = "Zona detectada: $resolvedName"
            } else {
                helperMessage = "Ubicación fijada en el mapa."
            }
            isSearching = false
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            resolveCurrentGps()
        }
    }

    val targetPoint = remember(pinLat, pinLng) { GeoPoint(pinLat, pinLng) }

    val mapView = remember {
        MapView(context).apply {
            setTileSource(AppTileSources.ESRI_STREET)
            setMultiTouchControls(true)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.SHOW_AND_FADEOUT)
            controller.setZoom(15.5)
            controller.setCenter(targetPoint)

            setOnTouchListener { view, event ->
                if (event.action == MotionEvent.ACTION_DOWN || event.action == MotionEvent.ACTION_MOVE) {
                    view.parent?.requestDisallowInterceptTouchEvent(true)
                }
                false
            }
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onDetach()
        }
    }

    LaunchedEffect(pinLat, pinLng, showMapPreview) {
        if (!showMapPreview) return@LaunchedEffect
        mapView.overlays.clear()

        val marker = Marker(mapView).apply {
            position = targetPoint
            setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            isDraggable = true
            setOnMarkerDragListener(object : Marker.OnMarkerDragListener {
                override fun onMarkerDrag(m: Marker) {}
                override fun onMarkerDragStart(m: Marker) {}
                override fun onMarkerDragEnd(m: Marker) {
                    pinLat = m.position.latitude
                    pinLng = m.position.longitude
                    onCoordinatesChanged(pinLat, pinLng)
                    scope.launch {
                        reverseGeocodeOsm(pinLat, pinLng)?.let { onValueChange(it) }
                    }
                }
            })
        }
        mapView.overlays.add(marker)

        val tapOverlay = MapEventsOverlay(object : MapEventsReceiver {
            override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                pinLat = p.latitude
                pinLng = p.longitude
                onCoordinatesChanged(pinLat, pinLng)
                scope.launch {
                    reverseGeocodeOsm(pinLat, pinLng)?.let { onValueChange(it) }
                }
                return true
            }

            override fun longPressHelper(p: GeoPoint): Boolean = false
        })
        mapView.overlays.add(0, tapOverlay)

        mapView.controller.animateTo(targetPoint)
        mapView.invalidate()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (label.isNotBlank()) {
            Text(
                text = label,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    if (suggestions.isNotEmpty()) suggestions = emptyList()
                },
                placeholder = {
                    Text(
                        text = placeholder,
                        fontSize = 13.sp,
                        color = SecondaryText
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText,
                    focusedContainerColor = SurfaceColor,
                    unfocusedContainerColor = SurfaceColor,
                    focusedBorderColor = ActionGreen,
                    unfocusedBorderColor = BorderColor,
                    cursorColor = ActionGreen
                ),
                modifier = Modifier.weight(1f)
            )

            Button(
                onClick = {
                    if (value.trim().length >= 3) {
                        scope.launch {
                            isSearching = true
                            val results = searchZonesOsm(value.trim())
                            suggestions = results
                            helperMessage = if (results.isEmpty()) {
                                "Sin coincidencias exactas. Toca el mapa o usa tu GPS."
                            } else {
                                "Selecciona la colonia correcta de la lista:"
                            }
                            isSearching = false
                        }
                    }
                },
                enabled = !isSearching && value.trim().length >= 3,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ActionGreen,
                    contentColor = SurfaceColor
                ),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 15.dp)
            ) {
                Text(
                    text = if (isSearching) "…" else "Buscar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        if (suggestions.isNotEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(Resume)
                    .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                suggestions.forEach { item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onValueChange(item.shortLabel)
                                pinLat = item.lat
                                pinLng = item.lng
                                onCoordinatesChanged(item.lat, item.lng)
                                suggestions = emptyList()
                                helperMessage = "Zona seleccionada: ${item.shortLabel}"
                            }
                            .padding(vertical = 6.dp, horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_map_pin),
                            contentDescription = null,
                            tint = ActionGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = item.fullLabel,
                            fontSize = 12.sp,
                            color = PrimaryText,
                            maxLines = 2
                        )
                    }
                }
            }
        }

        if (showMapPreview) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFF2F5F3))
                    .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(16.dp))
            ) {
                AndroidView(
                    factory = { mapView },
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(10.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(SurfaceColor)
                        .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(10.dp))
                        .clickable {
                            val fine = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            val coarse = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.ACCESS_COARSE_LOCATION
                            ) == PackageManager.PERMISSION_GRANTED
                            if (fine || coarse) {
                                resolveCurrentGps()
                            } else {
                                locationPermissionLauncher.launch(
                                    arrayOf(
                                        Manifest.permission.ACCESS_FINE_LOCATION,
                                        Manifest.permission.ACCESS_COARSE_LOCATION
                                    )
                                )
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_map_pin),
                            contentDescription = null,
                            tint = ActionGreen,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "Mi ubicación GPS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActionGreen
                        )
                    }
                }
            }
        }

        Text(
            text = helperMessage,
            fontSize = 11.sp,
            color = SecondaryText
        )
    }
}