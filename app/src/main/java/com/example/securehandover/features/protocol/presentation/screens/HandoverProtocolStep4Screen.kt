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
import com.example.securehandover.features.protocol.presentation.viewmodel.mandatory.ProtocolStep4VoiceViewModel

@Composable
fun HandoverProtocolStep4Screen(
    handoverId: String,
    viewModel: ProtocolStep4VoiceViewModel = hiltViewModel(),
    sharedViewModel: ProtocolSharedViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onFinishHandoverClick: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val sharedState by sharedViewModel.uiState.collectAsState()
    val handover = uiState.handover

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
        viewModel.startVoiceSession()
    }

    val audioPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleRecording(context, handoverId)
        }
    }

    fun handleRecordToggle() {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            viewModel.toggleRecording(context, handoverId)
        } else {
            audioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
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

    val buyerFirstName = handover?.buyerName?.substringBefore(" ") ?: "Comprador"
    val listingTitle = handover?.listingTitle ?: "el artículo"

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
                        ?: "Al completar este paso, se genera el acta y se libera el pago en custodia.",
                    buttonText = when {
                        uiState.isSubmitting -> "Generando acta…"
                        uiState.isRecording -> "Detener y validar voz"
                        uiState.hasValidRecording -> "Confirmar y emitir acta"
                        else -> "Grabar mi conformidad"
                    },
                    onButtonClick = {
                        when {
                            uiState.isRecording -> viewModel.stopRecordingAndValidate()
                            uiState.hasValidRecording -> {
                                viewModel.submitVoiceSignature(handoverId, onFinishHandoverClick)
                            }
                            else -> handleRecordToggle()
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "09 / PROTOCOLO DE ENTREGA",
                roleText = handover?.roleLabel ?: "Comprador"
            )

            ProtocolProgressBar(activeStep = 4)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Tu voz cierra el acuerdo.",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 28.sp
                )
                Text(
                    text = "$buyerFirstName, lee la frase completa y el código dinámico para dejar constancia de tu conformidad.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProtocolProductHeaderCard(
                handover = handover,
                formattedAmount = uiState.formattedAgreedAmount
            )

            CompletedPrerequisitesPill()

            DynamicVoiceChallengeCard(
                challenge = uiState.challenge,
                formattedTimer = uiState.formattedTimer,
                buyerFirstName = buyerFirstName,
                listingTitle = listingTitle,
                onRefreshChallenge = viewModel::regenerateChallenge
            )

            InteractiveVoiceCaptureSection(
                isRecording = uiState.isRecording,
                hasAudioFile = !uiState.audioPath.isNullOrBlank(),
                isPhraseValid = uiState.isPhraseValid,
                liveTranscript = uiState.liveTranscript,
                validationMessage = uiState.validationMessage,
                onToggleRecord = ::handleRecordToggle,
                onRetryRecord = ::handleRecordToggle
            )

            VoiceGuidanceAndWarningCards()

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}