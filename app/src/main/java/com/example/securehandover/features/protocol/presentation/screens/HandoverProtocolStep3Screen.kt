package com.example.securehandover.features.protocol.presentation.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.protocol.presentation.components.*
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolViewModel
import java.io.ByteArrayOutputStream

@Composable
fun HandoverProtocolStep3Screen(
    handoverId: String,
    viewModel: ProtocolViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var slotPhotos: Map<Int, ByteArray> by remember { mutableStateOf(emptyMap()) }
    var activeSlotIndex by remember { mutableIntStateOf(0) }
    var showFreezeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
    }

    fun Bitmap.asJpeg(): ByteArray = ByteArrayOutputStream().use { stream ->
        compress(Bitmap.CompressFormat.JPEG, 90, stream)
        stream.toByteArray()
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            slotPhotos = slotPhotos + (activeSlotIndex to bitmap.asJpeg())
        }
    }

    fun captureForSlot(slot: Int) {
        activeSlotIndex = slot
        cameraLauncher.launch(null)
    }

    FreezeHandoverDialog(
        visible = showFreezeDialog,
        isSubmitting = uiState.isSubmitting,
        onDismiss = { showFreezeDialog = false },
        onConfirmFreeze = { reason ->
            viewModel.freezeHandover(handoverId, reason) {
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
            ) {
                GlobalBottomActionBar(
                    infoText = uiState.errorMessage
                        ?: if (slotPhotos.isEmpty()) "Toma al menos una fotografía del producto."
                        else "${slotPhotos.size} fotografía(s) listas para cifrar.",
                    buttonText = when {
                        uiState.isSubmitting -> "Subiendo…"
                        slotPhotos.isEmpty() -> "Tomar evidencia"
                        else -> "Subir y continuar"
                    },
                    onButtonClick = {
                        if (slotPhotos.isEmpty()) {
                            captureForSlot(0)
                        } else {
                            viewModel.submitEvidencePhotos(
                                handoverId = handoverId,
                                photoBytes = slotPhotos.toSortedMap().values.toList(),
                                onSuccess = onContinueClick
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
                stepTitle = "08 / PROTOCOLO DE ENTREGA",
                roleText = uiState.handover?.roleLabel ?: "Comprador"
            )

            ProtocolProgressBar(activeStep = 3)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Escaneo y evidencia fotográfica.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Toma fotos del producto y del paquete tal como los recibes en el punto de encuentro.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProtocolProductHeaderCard(
                handover = uiState.handover,
                formattedAmount = uiState.formattedAgreedAmount
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                EvidencePhotoSlotCard(
                    title = "1. Estado del producto",
                    subtitlePending = "Toca para capturar el estado general",
                    isCaptured = slotPhotos.containsKey(0),
                    iconRes = R.drawable.ic_camera,
                    onClick = { captureForSlot(0) }
                )

                EvidencePhotoSlotCard(
                    title = "2. Número de serie o detalle",
                    subtitlePending = "Toca para capturar serie o etiqueta",
                    isCaptured = slotPhotos.containsKey(1),
                    iconRes = R.drawable.ic_id_card,
                    onClick = { captureForSlot(1) }
                )

                EvidencePhotoSlotCard(
                    title = "3. Empaque y accesorios",
                    subtitlePending = "Toca para tomar foto opcional",
                    isCaptured = slotPhotos.containsKey(2),
                    iconRes = R.drawable.ic_camera,
                    onClick = { captureForSlot(2) }
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(ExitColor)
                    .padding(18.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield_check),
                        contentDescription = null,
                        tint = ActionGreen,
                        modifier = Modifier
                            .size(24.dp)
                            .padding(top = 2.dp)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Evidencia inmutable",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActionGreen
                        )
                        Text(
                            text = "Registren cualquier detalle estético previo antes de firmar. Las fotos se cifran y adjuntan al acta digital.",
                            fontSize = 12.sp,
                            color = ActionGreen,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}