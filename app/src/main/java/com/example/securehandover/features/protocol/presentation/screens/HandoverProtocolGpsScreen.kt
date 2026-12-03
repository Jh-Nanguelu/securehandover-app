package com.example.securehandover.features.protocol.presentation.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.PrimaryText
import com.example.securehandover.core.ui.theme.SecondaryText
import com.example.securehandover.core.ui.theme.SurfaceColor
import com.example.securehandover.features.protocol.presentation.components.*
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolSharedViewModel
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolStep1GpsViewModel

@Composable
fun HandoverProtocolGpsScreen(
    handoverId: String,
    viewModel: ProtocolStep1GpsViewModel = hiltViewModel(),
    sharedViewModel: ProtocolSharedViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    var localGpsMessage by remember { mutableStateOf<String?>(null) }
    var showFreezeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
    }

    fun getLastKnownCoords(): Pair<Double, Double>? {
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        var best: android.location.Location? = null
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            if (!manager.isProviderEnabled(provider)) continue
            val candidate = runCatching { manager.getLastKnownLocation(provider) }.getOrNull()
            if (candidate != null && (best == null || candidate.time > best.time)) {
                best = candidate
            }
        }
        return best?.let { it.latitude to it.longitude }
    }

    fun validateCurrentLocation() {
        val coords = getLastKnownCoords()
        if (coords == null) {
            localGpsMessage = "No hay ubicación disponible. Activa el GPS e inténtalo de nuevo."
            return
        }
        viewModel.validateGps(handoverId, coords.first, coords.second) {
            onContinueClick()
        }
    }

    val locationPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        ) {
            validateCurrentLocation()
        }
    }

    FreezeHandoverDialog(
        visible = showFreezeDialog,
        isSubmitting = uiState.isSubmitting,
        onDismiss = { showFreezeDialog = false },
        onConfirmFreeze = { reason ->
            sharedViewModel.freezeHandover(handoverId, reason) {
                showFreezeDialog = false
                onReportFreezeClick()
            }
        }
    )

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceColor)
                    .navigationBarsPadding()
            ) {
                GlobalBottomActionBar(
                    infoText = uiState.errorMessage
                        ?: localGpsMessage
                        ?: uiState.infoMessage
                        ?: "Valida tu ubicación física en el punto seguro.",
                    buttonText = if (uiState.isSubmitting) "Validando…" else "Validar ubicación",
                    onButtonClick = {
                        val fine = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_FINE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        val coarse = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED

                        if (fine || coarse) {
                            validateCurrentLocation()
                        } else {
                            locationPermission.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    }
                )
                FreezeActionFooter(onClick = { showFreezeDialog = true })
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "06 / PROTOCOLO DE ENTREGA",
                roleText = uiState.handover?.roleLabel ?: "Comprador"
            )

            ProtocolProgressBar(activeStep = 1)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "El lugar también importa.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Primero, comprueba que ambas personas están en el punto de encuentro acordado.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProtocolProductHeaderCard(
                handover = uiState.handover,
                formattedAmount = uiState.formattedAgreedAmount
            )

            GpsMapCard(meetingPoint = uiState.handover?.meetingPoint)

            MeetingScheduleCard(
                handover = uiState.handover,
                isSubmitting = uiState.isSubmitting,
                onRequestCurrentCoords = { onCoords ->
                    val coords = getLastKnownCoords()
                    if (coords != null) {
                        onCoords(coords.first, coords.second)
                    } else {
                        localGpsMessage = "Activa el GPS para obtener tus coordenadas actuales."
                    }
                },
                onSaveScheduleAndPoint = { name, lat, lng, scheduledAt ->
                    sharedViewModel.saveMeetingPoint(handoverId, name, lat, lng, scheduledAt)
                }
            )

            GpsRangeStatusCard(
                handover = uiState.handover,
                distanceMeters = uiState.distanceMeters
            )

            Text(
                text = "Mantengan la ubicación activa y no se separen del punto durante la entrega.",
                fontSize = 12.sp,
                color = SecondaryText,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}