package com.example.securehandover.core.ui.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.CancellationSignal
import android.os.Looper
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.RiskText
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

@Composable
fun CurrentLocationButton(
    onLocationResolved: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    val locate = {
        scope.launch {
            isLoading = true
            errorMessage = null
            try {
                onLocationResolved(getCurrentLocationZone(context))
            } catch (error: Exception) {
                if (error !is CancellationException) {
                    errorMessage = error.message ?: "No se pudo obtener la ubicación."
                }
            } finally {
                isLoading = false
            }
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true || grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) locate() else errorMessage = "Permite la ubicación aproximada para usar esta opción."
    }

    TextButton(
        modifier = modifier,
        enabled = !isLoading,
        onClick = {
            val coarseGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
            val fineGranted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
            if (coarseGranted || fineGranted) locate()
            else permissionLauncher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
        }
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = ActionGreen)
        } else {
            Text("Usar ubicación actual", color = ActionGreen)
        }
    }

    if (errorMessage != null) {
        Text(text = errorMessage.orEmpty(), color = RiskText)
    }
}

@SuppressLint("MissingPermission")
private suspend fun getCurrentLocationZone(context: Context): String = withContext(Dispatchers.IO) {
    val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    val provider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
        .firstOrNull { runCatching { manager.isProviderEnabled(it) }.getOrDefault(false) }
        ?: LocationManager.PASSIVE_PROVIDER

    val lastLocation = runCatching {
        listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
    }.getOrNull()

    val location: Location = lastLocation ?: if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
        runCatching {
            suspendCancellableCoroutine<Location> { continuation ->
                val cancellationSignal = CancellationSignal()
                continuation.invokeOnCancellation { cancellationSignal.cancel() }
                manager.getCurrentLocation(provider, cancellationSignal, context.mainExecutor) { result ->
                    if (result != null && continuation.isActive) continuation.resume(result)
                    else if (continuation.isActive) continuation.resumeWithException(
                        IllegalStateException("No se encontró ubicación recente.")
                    )
                }
            }
        }.getOrNull()
    } else {
        runCatching {
            suspendCancellableCoroutine<Location> { continuation ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        if (continuation.isActive) continuation.resume(location)
                    }

                    @Deprecated("Deprecated in Android")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) = Unit
                    override fun onProviderEnabled(provider: String) = Unit
                    override fun onProviderDisabled(provider: String) = Unit
                }
                continuation.invokeOnCancellation { manager.removeUpdates(listener) }
                manager.requestSingleUpdate(provider, listener, Looper.getMainLooper())
            }
        }.getOrNull()
    } ?: lastLocation ?: throw IllegalStateException("Activa la ubicación del dispositivo e inténtalo de nuevo.")

    @Suppress("DEPRECATION")
    val address: Address? = runCatching {
        Geocoder(context, Locale.getDefault())
            .getFromLocation(location.latitude, location.longitude, 1)
            ?.firstOrNull()
    }.getOrNull()

    val area = address?.subLocality?.takeIf { it.isNotBlank() }
        ?: address?.locality?.takeIf { it.isNotBlank() }
    val city = address?.locality?.takeIf { it.isNotBlank() && it != area }
        ?: address?.adminArea?.takeIf { it.isNotBlank() && it != area }
    listOfNotNull(area, city).joinToString(", ").ifBlank { "Roma Norte, CDMX" }
}
