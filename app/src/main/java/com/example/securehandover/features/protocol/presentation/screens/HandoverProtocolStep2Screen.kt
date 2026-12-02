package com.example.securehandover.features.protocol.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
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
import androidx.fragment.app.FragmentActivity
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.PrimaryText
import com.example.securehandover.core.ui.theme.SecondaryText
import com.example.securehandover.core.ui.theme.SurfaceColor
import com.example.securehandover.features.protocol.presentation.components.*
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolSharedViewModel
import com.example.securehandover.features.protocol.presentation.viewmodel.review.ProtocolStep2QrViewModel
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.seconds

@Composable
fun HandoverProtocolStep2Screen(
    handoverId: String,
    viewModel: ProtocolStep2QrViewModel = hiltViewModel(),
    sharedViewModel: ProtocolSharedViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
    onHandoverCompleted: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current
    val handover = uiState.handover
    val sharedState by sharedViewModel.uiState.collectAsState()

    val isHandoverCompleted = handover?.status == "completed" || (handover?.currentStep ?: 0) >= 5

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.setShowQrScanner(true)
        } else {
            viewModel.setBiometricMessage("Activa el permiso de cámara o ingresa el PIN de 6 dígitos.")
        }
    }

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
    }

    LaunchedEffect(isHandoverCompleted) {
        if (isHandoverCompleted && uiState.isSeller) {
            onHandoverCompleted()
        }
    }

    LaunchedEffect(handoverId, uiState.isSeller, uiState.sellerCodeUnlocked, isHandoverCompleted) {
        if (uiState.isSeller && uiState.sellerCodeUnlocked && !isHandoverCompleted) {
            while (true) {
                delay(4.seconds)
                viewModel.loadHandover(handoverId)
            }
        }
    }

    tailrec fun android.content.Context.findFragmentActivity(): FragmentActivity? = when (this) {
        is FragmentActivity -> this
        is android.content.ContextWrapper -> baseContext.findFragmentActivity()
        else -> null
    }

    fun launchBiometricPrompt() {
        viewModel.setBiometricMessage(null)
        val activity = context.findFragmentActivity()
        if (activity == null) {
            viewModel.setBiometricMessage("No se pudo obtener la actividad biométrica.")
            return
        }

        val isApi30Plus = Build.VERSION.SDK_INT >= Build.VERSION_CODES.R
        val authenticators = if (isApi30Plus) {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK or
                    BiometricManager.Authenticators.DEVICE_CREDENTIAL
        } else {
            BiometricManager.Authenticators.BIOMETRIC_STRONG or
                    BiometricManager.Authenticators.BIOMETRIC_WEAK
        }

        when (BiometricManager.from(activity).canAuthenticate(authenticators)) {
            BiometricManager.BIOMETRIC_SUCCESS -> Unit
            BiometricManager.BIOMETRIC_ERROR_NONE_ENROLLED -> {
                viewModel.setBiometricMessage("Registra una huella o PIN de bloqueo en los ajustes del teléfono.")
                return
            }
            else -> {
                viewModel.setBiometricMessage("La autenticación biométrica no está disponible en este dispositivo.")
                return
            }
        }

        runCatching {
            val prompt = BiometricPrompt(
                activity,
                ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        super.onAuthenticationSucceeded(result)
                        viewModel.onSellerBiometricSuccess(handoverId)
                    }

                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        super.onAuthenticationError(errorCode, errString)
                        if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                            errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON
                        ) {
                            viewModel.setBiometricMessage(errString.toString())
                        }
                    }

                    override fun onAuthenticationFailed() {
                        super.onAuthenticationFailed()
                        viewModel.setBiometricMessage("Huella no reconocida. Intenta nuevamente.")
                    }
                }
            )

            val promptInfoBuilder = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Autorización del vendedor")
                .setSubtitle("Confirma tu identidad para liberar el código QR de entrega")
                .setAllowedAuthenticators(authenticators)

            if (!isApi30Plus) {
                promptInfoBuilder.setNegativeButtonText("Cancelar")
            }

            prompt.authenticate(promptInfoBuilder.build())
        }.onFailure { e ->
            viewModel.setBiometricMessage(e.message ?: "Error al abrir el lector biométrico.")
        }
    }

    if (uiState.showQrScanner) {
        QrScannerDialog(
            onDismiss = { viewModel.setShowQrScanner(false) },
            onQrScanned = { scannedValue ->
                viewModel.setShowQrScanner(false)
                viewModel.verifyQrCode(handoverId, scannedValue, onContinueClick)
            }
        )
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

    val currentStep = handover?.currentStep ?: 2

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
                if (uiState.isSeller) {
                    GlobalBottomActionBar(
                        infoText = uiState.biometricMessage
                            ?: uiState.errorMessage
                            ?: when {
                                isHandoverCompleted -> "Traspaso completado. Ya puedes consultar el acta digital."
                                currentStep == 3 -> "QR verificado por el comprador. Esperando que tome las 2 fotos de evidencia…"
                                currentStep == 4 -> "Fotos registradas. Esperando la firma de voz del comprador…"
                                uiState.sellerCodeUnlocked -> "Muestra este QR al comprador para que él continúe con las fotos y firma de voz."
                                else -> "Valida tu huella digital para liberar el código QR de entrega."
                            },
                        buttonText = when {
                            uiState.isSubmitting -> "Validando…"
                            isHandoverCompleted -> "Ver acta digital"
                            uiState.sellerCodeUnlocked -> "Actualizar estado"
                            else -> "Autorizar con huella"
                        },
                        onButtonClick = {
                            when {
                                isHandoverCompleted -> onHandoverCompleted()
                                uiState.sellerCodeUnlocked -> viewModel.loadHandover(handoverId)
                                else -> launchBiometricPrompt()
                            }
                        }
                    )
                } else {
                    GlobalBottomActionBar(
                        infoText = uiState.biometricMessage
                            ?: uiState.errorMessage
                            ?: if (uiState.buyerQrVerified) {
                                "Código QR verificado. Ya puedes tomar las fotos de evidencia."
                            } else {
                                "Pide al vendedor su código QR y escanéalo para continuar."
                            },
                        buttonText = when {
                            uiState.isSubmitting -> "Verificando…"
                            uiState.buyerQrVerified -> "Continuar a evidencia"
                            else -> "Escanear QR del vendedor"
                        },
                        onButtonClick = {
                            if (uiState.buyerQrVerified) {
                                onContinueClick()
                            } else {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    viewModel.setShowQrScanner(true)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            }
                        }
                    )
                }
                FreezeActionFooter(onClick = { sharedViewModel.setShowFreezeDialog(true) })
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "07 / PROTOCOLO DE ENTREGA",
                roleText = handover?.roleLabel ?: if (uiState.isSeller) "Vendedor" else "Comprador"
            )

            ProtocolProgressBar(activeStep = currentStep.coerceIn(2, 4))

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (uiState.isSeller) {
                        "Solo tú puedes autorizar la entrega."
                    } else {
                        "Verifica el código del vendedor."
                    },
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 28.sp
                )
                Text(
                    text = if (uiState.isSeller) {
                        "Tu huella libera el código QR. El comprador debe escanearlo para tomar las fotos de recepción."
                    } else {
                        "Cuando el vendedor autorice con su huella, escanea su código QR o ingresa el PIN de 6 dígitos."
                    },
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProtocolProductHeaderCard(
                handover = handover,
                formattedAmount = uiState.formattedAgreedAmount
            )

            if (uiState.isSeller) {
                SellerBiometricStatusSection(
                    isUnlocked = uiState.sellerCodeUnlocked,
                    formattedPin = viewModel.getDeterministicPin(handoverId),
                    qrPayload = viewModel.getQrPayload(handoverId)
                )
            } else {
                BuyerPinVerificationCard(
                    pinValue = uiState.manualPinInput,
                    isSubmitting = uiState.isSubmitting,
                    onPinChange = viewModel::onManualPinChanged,
                    onValidatePin = {
                        viewModel.submitManualPin(handoverId, onContinueClick)
                    }
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}