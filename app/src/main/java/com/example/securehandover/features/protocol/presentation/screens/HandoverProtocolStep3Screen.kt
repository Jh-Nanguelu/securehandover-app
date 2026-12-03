package com.example.securehandover.features.protocol.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.example.securehandover.features.protocol.presentation.viewmodel.buyer.ProtocolStep3PhotoViewModel

@Composable
fun HandoverProtocolStep3Screen(
    handoverId: String,
    viewModel: ProtocolStep3PhotoViewModel = hiltViewModel(),
    sharedViewModel: ProtocolSharedViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val sharedState by sharedViewModel.uiState.collectAsState()
    val context = LocalContext.current
    val handover = uiState.handover

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { saved ->
        viewModel.onFullPhotoCaptured(context, handoverId, saved)
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val uri = viewModel.prepareCaptureUri(
                context = context,
                handoverId = handoverId,
                slot = uiState.activeSlot
            )
            takePictureLauncher.launch(uri)
        } else {
            viewModel.setCameraError("Activa el permiso de cámara para capturar la evidencia.")
        }
    }

    fun requestPhotoForSlot(slot: Int) {
        val uri = viewModel.prepareCaptureUri(
            context = context,
            handoverId = handoverId,
            slot = slot
        )
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (granted) {
            takePictureLauncher.launch(uri)
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    FreezeHandoverDialog(
        visible = sharedState.showFreezeDialog,
        isSubmitting = sharedState.isSubmitting,
        onDismiss = { sharedViewModel.setShowFreezeDialog(false) },
        onConfirmFreeze = { reason ->
            sharedViewModel.freezeHandover(handoverId, reason) {
                sharedViewModel.setShowFreezeDialog(false)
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
                    infoText = uiState.cameraError
                        ?: uiState.errorMessage
                        ?: "${uiState.capturedCount} de 2 fotos obligatorias",
                    buttonText = when {
                        uiState.isSubmitting -> "Subiendo evidencia…"
                        !uiState.photos.containsKey(0) -> "Tomar foto 1 (Paquete)"
                        !uiState.photos.containsKey(1) -> "Tomar foto 2 (Funcionando)"
                        else -> "Continuar a firma de voz"
                    },
                    onButtonClick = {
                        when {
                            !uiState.photos.containsKey(0) -> requestPhotoForSlot(0)
                            !uiState.photos.containsKey(1) -> requestPhotoForSlot(1)
                            else -> viewModel.uploadMandatoryPhotos(handoverId, onContinueClick)
                        }
                    }
                )
                FreezeActionFooter(onClick = { sharedViewModel.setShowFreezeDialog(true) })
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "08 / PROTOCOLO DE ENTREGA",
                roleText = handover?.roleLabel ?: "Comprador"
            )

            ProtocolProgressBar(activeStep = 3)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Comprueba. Luego documenta.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 28.sp
                )
                val sellerFirstName = handover?.sellerName?.substringBefore(" ") ?: "el vendedor"
                Text(
                    text = "Código de $sellerFirstName verificado. Toma ambas fotos con la cámara antes de continuar.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProtocolProductHeaderCard(
                handover = handover,
                formattedAmount = uiState.formattedAgreedAmount
            )

            QrScannedConfirmationBanner(
                pinCode = viewModel.getDeterministicPin(handoverId),
                handoverCode = handover?.handoverCode ?: handoverId.take(8).uppercase()
            )

            MandatoryEvidencePhotoCard(
                title = "Paquete y contenido",
                emptyHint = "Toca para fotografiar la caja, accesorios y estado",
                capturedHint = "Caja, accesorios y estado al recibir",
                photoBytes = uiState.photos[0],
                onCaptureClick = { requestPhotoForSlot(0) }
            )

            MandatoryEvidencePhotoCard(
                title = "Producto funcionando",
                emptyHint = "Toca para fotografiar el artículo encendido o probado",
                capturedHint = "Enciende y prueba el artículo antes de fotografiar",
                photoBytes = uiState.photos[1],
                onCaptureClick = { requestPhotoForSlot(1) }
            )

            DisputeWarningCallout()

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}