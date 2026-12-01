package com.example.securehandover.features.protocol.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.protocol.presentation.components.*
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolViewModel
import java.io.File

@Composable
fun HandoverProtocolStep4Screen(
    handoverId: String,
    viewModel: ProtocolViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onFinishHandoverClick: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()

    var isRecording by remember { mutableStateOf(false) }
    var recorder by remember { mutableStateOf<MediaRecorder?>(null) }
    var audioFile by remember { mutableStateOf<File?>(null) }
    var durationSeconds by remember { mutableDoubleStateOf(0.0) }
    var startedAt by remember { mutableLongStateOf(0L) }
    var showFreezeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
    }

    DisposableEffect(Unit) {
        onDispose {
            runCatching {
                recorder?.stop()
                recorder?.release()
            }
        }
    }

    fun startRecording() {
        val file = File(context.cacheDir, "handover-$handoverId-${System.currentTimeMillis()}.m4a")
        val mediaRecorder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            MediaRecorder(context)
        } else {
            @Suppress("DEPRECATION")
            MediaRecorder()
        }.apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.MPEG_4)
            setAudioEncoder(MediaRecorder.AudioEncoder.AAC)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        recorder = mediaRecorder
        audioFile = file
        startedAt = System.currentTimeMillis()
        isRecording = true
    }

    fun stopRecording() {
        runCatching {
            recorder?.stop()
            recorder?.release()
        }
        recorder = null
        isRecording = false
        durationSeconds = ((System.currentTimeMillis() - startedAt).coerceAtLeast(1500L) / 1000.0)
    }

    val audioPermission = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRecording()
    }

    fun toggleMic() {
        if (isRecording) {
            stopRecording()
        } else {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
            if (granted) startRecording() else audioPermission.launch(Manifest.permission.RECORD_AUDIO)
        }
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

    val hasAudio = audioFile != null && !isRecording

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
                        ?: if (hasAudio) "Firma grabada. Lista para emitir el acta digital."
                        else "Graba una declaración breve de aceptación.",
                    buttonText = when {
                        uiState.isSubmitting -> "Finalizando…"
                        isRecording -> "Detener y finalizar"
                        hasAudio -> "Enviar firma y finalizar"
                        else -> "Grabar declaración"
                    },
                    onButtonClick = {
                        if (isRecording) {
                            stopRecording()
                            val bytes = audioFile?.readBytes()
                            if (bytes != null) {
                                viewModel.submitVoiceSignature(
                                    handoverId = handoverId,
                                    audioBytes = bytes,
                                    durationSeconds = durationSeconds,
                                    onSuccess = onFinishHandoverClick
                                )
                            }
                        } else if (hasAudio) {
                            val bytes = audioFile?.readBytes()
                            if (bytes != null) {
                                viewModel.submitVoiceSignature(
                                    handoverId = handoverId,
                                    audioBytes = bytes,
                                    durationSeconds = durationSeconds,
                                    onSuccess = onFinishHandoverClick
                                )
                            }
                        } else {
                            toggleMic()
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
                stepTitle = "09 / PROTOCOLO DE ENTREGA",
                roleText = uiState.handover?.roleLabel ?: "Comprador"
            )

            ProtocolProgressBar(activeStep = 4)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Firma de voz del comprador.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )
                Text(
                    text = "Lee la siguiente declaración en voz alta para confirmar la entrega y liberar el pago.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            val productName = uiState.handover?.listingTitle ?: "el artículo"
            val sellerName = uiState.handover?.sellerName ?: "el vendedor"

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Resume),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "DECLARACIÓN DE CONFORMIDAD",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionGreen,
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "“Acepto la recepción del producto $productName en las condiciones acordadas y autorizo la liberación de ${uiState.formattedAgreedAmount} a $sellerName.”",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = PrimaryText,
                        lineHeight = 22.sp
                    )
                }
            }

            VoiceRecorderCard(
                isRecording = isRecording,
                hasRecording = hasAudio,
                onToggleRecording = { toggleMic() }
            )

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
                            text = "Firma biométrica por voz",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActionGreen
                        )
                        Text(
                            text = "El audio grabado se resguarda junto con la evidencia para validar la entrega y generar el acta digital.",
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