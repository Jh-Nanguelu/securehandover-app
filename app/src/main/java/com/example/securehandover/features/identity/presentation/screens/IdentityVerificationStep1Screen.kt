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
fun IdentityVerificationStep1Screen(
    viewModel: IdentityViewModel,
    onBackClick: () -> Unit = {},
    onContinueToSelfie: () -> Unit = {}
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

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val bothSidesCaptured = uiState.frontImage != null && uiState.backImage != null

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            GlobalBottomActionBar(
                infoText = if (bothSidesCaptured) {
                    "Frente y reverso de INE validados."
                } else {
                    "La captura se realiza automáticamente al enfocar tu INE."
                },
                buttonText = if (bothSidesCaptured) "Continuar a selfie" else "Escaneando INE…",
                onButtonClick = {
                    if (bothSidesCaptured) onContinueToSelfie()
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
                stepTitle = "03 / IDENTIDAD · PASO 1 DE 2",
                roleText = "Comprador"
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Escanea tu INE vigente.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Encuadra tu credencial; detectaremos frente y reverso automáticamente.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            if (hasCameraPermission) {
                LiveBiometricCameraView(
                    useFrontCamera = false,
                    isOvalGuide = false,
                    feedbackText = uiState.liveFeedback,
                    isCompleted = bothSidesCaptured,
                    onFrameAnalyzed = viewModel::onIneFrameCaptured
                )
            } else {
                OutlinedButton(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Permitir acceso a cámara")
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (uiState.frontImage != null) "✓ Frente de INE validado" else "1. Frente pendiente",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (uiState.frontImage != null) ActionGreen else SecondaryText
                    )
                    Text(
                        text = if (uiState.backImage != null) "✓ Reverso de INE validado" else "2. Reverso pendiente",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (uiState.backImage != null) ActionGreen else SecondaryText
                    )
                    if (uiState.frontImage != null || uiState.backImage != null) {
                        TextButton(onClick = viewModel::resetIneCapture) {
                            Text("Volver a escanear INE", color = ActionGreen, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}