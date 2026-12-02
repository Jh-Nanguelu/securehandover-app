package com.example.securehandover.features.protocol.presentation.components

import android.app.DatePickerDialog
import android.app.TimePickerDialog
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class PlaceSearchSuggestion(
    val displayName: String,
    val shortName: String,
    val lat: Double,
    val lng: Double
)

private suspend fun searchPlacesInApp(query: String): List<PlaceSearchSuggestion> =
    withContext(Dispatchers.IO) {
        runCatching {
            val encoded = URLEncoder.encode("$query, Chiapas, Mexico", "UTF-8")
            val url = URL(
                "https://nominatim.openstreetmap.org/search?q=$encoded&format=json&limit=5&addressdetails=1"
            )
            val conn = (url.openConnection() as HttpURLConnection).apply {
                setRequestProperty("User-Agent", "SecureHandover/1.0 (Android; contact@securehandover.app)")
                connectTimeout = 5000
                readTimeout = 5000
            }
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val arr = JSONArray(body)
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val full = obj.getString("display_name")
                val parts = full.split(",").map { it.trim() }
                val shortLabel = parts.take(2).joinToString(", ")
                PlaceSearchSuggestion(
                    displayName = full,
                    shortName = shortLabel,
                    lat = obj.getDouble("lat"),
                    lng = obj.getDouble("lon")
                )
            }
        }.getOrDefault(emptyList())
    }

@Composable
fun MeetingScheduleCard(
    handover: ProtocolHandover?,
    isSubmitting: Boolean,
    onRequestCurrentCoords: ((Double, Double) -> Unit) -> Unit,
    onSaveScheduleAndPoint: (name: String, lat: Double, lng: Double, scheduledAt: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showEditDialog by remember { mutableStateOf(false) }

    val pointName = handover?.meetingPoint?.name ?: "Punto seguro acordado"
    val scheduledLabel = handover?.meetingPoint?.scheduledAt?.takeIf { it.isNotBlank() }
        ?: "Por definir fecha y hora"
    val counterpartName = handover?.counterpartName ?: "la contraparte"

    val lightFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = PrimaryText,
        unfocusedTextColor = PrimaryText,
        focusedContainerColor = SurfaceColor,
        unfocusedContainerColor = SurfaceColor,
        focusedBorderColor = ActionGreen,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = ActionGreen,
        unfocusedLabelColor = SecondaryText,
        cursorColor = ActionGreen
    )

    if (showEditDialog) {
        val currentPoint = handover?.meetingPoint
        var searchQuery by remember(currentPoint?.name) { mutableStateOf(pointName) }
        var selectedPlaceName by remember(currentPoint?.name) { mutableStateOf(pointName) }
        var selectedLat by remember(currentPoint?.lat) {
            mutableDoubleStateOf(currentPoint?.lat ?: 16.7516)
        }
        var selectedLng by remember(currentPoint?.lng) {
            mutableDoubleStateOf(currentPoint?.lng ?: -93.1030)
        }
        var suggestions by remember { mutableStateOf<List<PlaceSearchSuggestion>>(emptyList()) }
        var isSearching by remember { mutableStateOf(false) }

        val calendar = remember { Calendar.getInstance() }
        var isTodaySelected by remember { mutableStateOf(true) }
        var timeValidationError by remember { mutableStateOf<String?>(null) }

        fun isSameDay(a: Calendar, b: Calendar): Boolean =
            a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
                    a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

        fun isPastTimeToday(hour: Int, minute: Int): Boolean {
            val now = Calendar.getInstance()
            return hour < now.get(Calendar.HOUR_OF_DAY) ||
                    (hour == now.get(Calendar.HOUR_OF_DAY) && minute < now.get(Calendar.MINUTE))
        }

        var selectedDateText by remember {
            mutableStateOf(
                handover?.meetingPoint?.scheduledAt?.substringBefore("·")?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: SimpleDateFormat("EEE d MMM", Locale("es", "MX")).format(calendar.time)
            )
        }
        var selectedTimeText by remember {
            mutableStateOf(
                handover?.meetingPoint?.scheduledAt?.substringAfter("·", "")?.trim()
                    ?.takeIf { it.isNotBlank() }
                    ?: run {
                        val now = Calendar.getInstance()
                        String.format(
                            Locale.getDefault(),
                            "%02d:%02d h",
                            now.get(Calendar.HOUR_OF_DAY),
                            now.get(Calendar.MINUTE)
                        )
                    }
            )
        }

        fun openDatePicker() {
            val minDayStart = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis

            val dialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    calendar.set(year, month, day)
                    val now = Calendar.getInstance()
                    isTodaySelected = isSameDay(calendar, now)
                    selectedDateText = SimpleDateFormat("EEE d MMM", Locale("es", "MX"))
                        .format(calendar.time)

                    val currentHour = calendar.get(Calendar.HOUR_OF_DAY)
                    val currentMinute = calendar.get(Calendar.MINUTE)
                    if (isTodaySelected && isPastTimeToday(currentHour, currentMinute)) {
                        calendar.set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY))
                        calendar.set(Calendar.MINUTE, now.get(Calendar.MINUTE))
                        selectedTimeText = String.format(
                            Locale.getDefault(),
                            "%02d:%02d h",
                            now.get(Calendar.HOUR_OF_DAY),
                            now.get(Calendar.MINUTE)
                        )
                    }
                    timeValidationError = null
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            )
            dialog.datePicker.minDate = minDayStart
            dialog.show()
        }

        fun openTimePicker() {
            val initialHour = calendar.get(Calendar.HOUR_OF_DAY)
            val initialMinute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(
                context,
                { _, hour, minute ->
                    val now = Calendar.getInstance()
                    if (isTodaySelected && isPastTimeToday(hour, minute)) {
                        calendar.set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY))
                        calendar.set(Calendar.MINUTE, now.get(Calendar.MINUTE))
                        selectedTimeText = String.format(
                            Locale.getDefault(),
                            "%02d:%02d h",
                            now.get(Calendar.HOUR_OF_DAY),
                            now.get(Calendar.MINUTE)
                        )
                        timeValidationError = "No puedes elegir una hora que ya pasó hoy."
                    } else {
                        calendar.set(Calendar.HOUR_OF_DAY, hour)
                        calendar.set(Calendar.MINUTE, minute)
                        selectedTimeText = String.format(
                            Locale.getDefault(),
                            "%02d:%02d h",
                            hour,
                            minute
                        )
                        timeValidationError = null
                    }
                },
                initialHour,
                initialMinute,
                true
            ).show()
        }

        Dialog(
            onDismissRequest = { showEditDialog = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Acordar punto y cita",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )

                    Text(
                        text = "Busca una plaza o colonia, toca el mapa para ajustar el pin o calcula el punto intermedio.",
                        fontSize = 12.sp,
                        color = SecondaryText,
                        lineHeight = 16.sp
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            label = { Text("Buscar lugar o colonia") },
                            placeholder = { Text("Ej. La Misión, Tuxtla Gutiérrez") },
                            singleLine = true,
                            colors = lightFieldColors,
                            modifier = Modifier.weight(1f)
                        )

                        Button(
                            onClick = {
                                if (searchQuery.trim().length >= 3) {
                                    scope.launch {
                                        isSearching = true
                                        suggestions = searchPlacesInApp(searchQuery.trim())
                                        suggestions.firstOrNull()?.let { first ->
                                            selectedPlaceName = first.shortName
                                            selectedLat = first.lat
                                            selectedLng = first.lng
                                        }
                                        isSearching = false
                                    }
                                }
                            },
                            enabled = !isSearching,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionGreen,
                                contentColor = SurfaceColor
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                        ) {
                            Text(if (isSearching) "…" else "Buscar", fontSize = 12.sp)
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
                                Text(
                                    text = item.displayName,
                                    fontSize = 11.sp,
                                    color = PrimaryText,
                                    maxLines = 2,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedPlaceName = item.shortName
                                            searchQuery = item.shortName
                                            selectedLat = item.lat
                                            selectedLng = item.lng
                                            suggestions = emptyList()
                                        }
                                        .padding(vertical = 4.dp, horizontal = 6.dp)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(185.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(16.dp))
                    ) {
                        InAppInteractiveMapView(
                            latitude = selectedLat,
                            longitude = selectedLng,
                            interactive = true,
                            modifier = Modifier.fillMaxSize(),
                            onLocationPicked = { lat, lng ->
                                selectedLat = lat
                                selectedLng = lng
                            }
                        )
                    }

                    Text(
                        text = "Seleccionado: $selectedPlaceName",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionGreen
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = {
                                onRequestCurrentCoords { myLat, myLng ->
                                    val baseLat = handover?.meetingPoint?.lat ?: myLat
                                    val baseLng = handover?.meetingPoint?.lng ?: myLng
                                    selectedLat = (myLat + baseLat) / 2.0
                                    selectedLng = (myLng + baseLng) / 2.0
                                    selectedPlaceName = "Punto intermedio acordado"
                                    searchQuery = selectedPlaceName
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, ActionGreen)
                        ) {
                            Text(
                                text = "Punto intermedio",
                                color = ActionGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onRequestCurrentCoords { myLat, myLng ->
                                    selectedLat = myLat
                                    selectedLng = myLng
                                    selectedPlaceName = "Ubicación actual en punto público"
                                    searchQuery = selectedPlaceName
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Text(
                                text = "Mi ubicación",
                                color = PrimaryText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { openDatePicker() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Text(
                                text = "Fecha: $selectedDateText",
                                color = PrimaryText,
                                fontSize = 12.sp
                            )
                        }

                        OutlinedButton(
                            onClick = { openTimePicker() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderColor)
                        ) {
                            Text(
                                text = "Hora: $selectedTimeText",
                                color = PrimaryText,
                                fontSize = 12.sp
                            )
                        }
                    }

                    if (timeValidationError != null) {
                        Text(
                            text = timeValidationError.orEmpty(),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(onClick = { showEditDialog = false }) {
                            Text("Cancelar", color = SecondaryText)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val finalName = selectedPlaceName.ifBlank { searchQuery.trim() }
                                val now = Calendar.getInstance()
                                if (isTodaySelected && isPastTimeToday(
                                        calendar.get(Calendar.HOUR_OF_DAY),
                                        calendar.get(Calendar.MINUTE)
                                    )
                                ) {
                                    calendar.set(Calendar.HOUR_OF_DAY, now.get(Calendar.HOUR_OF_DAY))
                                    calendar.set(Calendar.MINUTE, now.get(Calendar.MINUTE))
                                    selectedTimeText = String.format(
                                        Locale.getDefault(),
                                        "%02d:%02d h",
                                        now.get(Calendar.HOUR_OF_DAY),
                                        now.get(Calendar.MINUTE)
                                    )
                                    timeValidationError = "No puedes elegir una hora que ya pasó hoy."
                                    return@Button
                                }
                                if (finalName.length >= 3) {
                                    onSaveScheduleAndPoint(
                                        finalName,
                                        selectedLat,
                                        selectedLng,
                                        "$selectedDateText · $selectedTimeText"
                                    )
                                    showEditDialog = false
                                }
                            },
                            enabled = !isSubmitting,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionGreen,
                                contentColor = SurfaceColor
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Guardar cita", fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_calendar),
                        contentDescription = null,
                        tint = ActionGreen,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = scheduledLabel,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                }

                Text(
                    text = "Acordar / Editar",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ActionGreen,
                    modifier = Modifier.clickable { showEditDialog = true }
                )
            }

            Text(
                text = pointName,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )

            Text(
                text = "Punto público acordado con $counterpartName para validar la entrega presencial.",
                fontSize = 12.sp,
                color = SecondaryText,
                lineHeight = 16.sp
            )

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 4.dp),
                thickness = 1.dp,
                color = BorderColor
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cita",
                    fontSize = 12.sp,
                    color = SecondaryText
                )

                Text(
                    text = "Aceptada por ambos",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = ActionGreen
                )
            }
        }
    }
}