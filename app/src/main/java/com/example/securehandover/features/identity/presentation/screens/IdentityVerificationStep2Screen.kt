package com.example.securehandover.features.identity.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.identity.presentation.components.LiveBiometricCameraView
import com.example.securehandover.features.identity.presentation.viewmodel.IdentityViewModel

@Composable
fun IdentityVerificationStep2Screen(
    viewModel: IdentityViewModel,
    onBackClick: () -> Unit = {},
    onVerifiedSuccess: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasCameraPermission = granted
    }

    LaunchedEffect(uiState.isVerified) {
        if (uiState.isVerified) {
            onVerifiedSuccess()
        }
    }

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            GlobalBottomActionBar(
                infoText = uiState.errorMessage
                    ?: if (uiState.isSubmitting) "Validando documentos en el servidor…" else "Sigue las instrucciones en pantalla.",
                buttonText = when {
                    uiState.isSubmitting -> "Verificando…"
                    uiState.errorMessage != null -> "Reintentar"
                    else -> "Validación automática"
                },
                onButtonClick = {
                    if (uiState.errorMessage != null) {
                        if (uiState.selfieImage != null) viewModel.submitVerification()
                        else viewModel.retrySelfie()
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "04 / IDENTIDAD · PASO 2 DE 2",
                roleText = "Comprador"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Confirma que eres tú.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Text(
                    text = "Realiza los movimientos solicitados dentro del óvalo; capturaremos tu selfie al instante.",
                    fontSize = 13.sp,
                    color = SecondaryText
                )
            }

            if (hasCameraPermission) {
                LiveBiometricCameraView(
                    useFrontCamera = true,
                    isOvalGuide = true,
                    feedbackText = uiState.liveFeedback,
                    isCompleted = uiState.selfieImage != null,
                    onFrameAnalyzed = viewModel::onSelfieFrameCaptured
                )
            } else {
                OutlinedButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Permitir acceso a cámara frontal")
                }
            }

            if (uiState.errorMessage != null) {
                Text(text = uiState.errorMessage.orEmpty(), color = RiskText, fontSize = 12.sp)
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ExitColor),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Verificación biométrica instantánea",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                    Text(
                        text = "Comprobamos prueba de vida en tiempo real y validamos tu INE automáticamente para que puedas ofertar de inmediato.",
                        fontSize = 12.sp,
                        color = SecondaryText
                    )
                }
            }
        }
    }
}