package com.example.securehandover.features.identity.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.securehandover.R
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.identity.presentation.components.IneAnimationCard
import com.example.securehandover.features.identity.presentation.viewmodel.IdentityViewModel
import java.io.ByteArrayOutputStream
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel

@Composable
fun IdentityVerificationStep1Screen(
    viewModel: IdentityViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onScanIneClick: () -> Unit = {}
) {
    val front by viewModel.frontImage.collectAsState()
    val back by viewModel.backImage.collectAsState()

    fun Bitmap.asJpeg(): ByteArray = ByteArrayOutputStream().use { stream ->
        compress(Bitmap.CompressFormat.JPEG, 90, stream)
        stream.toByteArray()
    }

    val frontLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) viewModel.setFront(bitmap.asJpeg())
    }
    val backLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) viewModel.setBack(bitmap.asJpeg())
    }

    var pendingCameraCapture by remember { mutableStateOf<String?>(null) }
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) {
            when (pendingCameraCapture) {
                "front" -> frontLauncher.launch(null)
                "back" -> backLauncher.launch(null)
            }
        }
        pendingCameraCapture = null
    }

    val context = LocalContext.current

    AppScaffold(showBackButton = true, onBackClick = onBackClick, bottomBar = {
        GlobalBottomActionBar(
            infoText = if (front != null && back != null) "Ambos lados capturados." else "Captura el frente y el reverso de tu INE.",
            buttonText = if (front != null && back != null) "Continuar a selfie" else if (front == null) "Capturar frente" else "Capturar reverso",
            onButtonClick = {
                if (front == null) {
                    when {
                        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> frontLauncher.launch(null)
                        else -> {
                            pendingCameraCapture = "front"
                            cameraPermission.launch(Manifest.permission.CAMERA)
                        }
                    }
                } else if (back == null) {
                    when {
                        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED -> backLauncher.launch(null)
                        else -> {
                            pendingCameraCapture = "back"
                            cameraPermission.launch(Manifest.permission.CAMERA)
                        }
                    }
                } else onScanIneClick()
            }
        )
    }) { innerPadding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Reusable Screen Header Indicator (03 / IDENTIDAD · PASO 1 DE 2 + Comprador badge)
            ScreenHeaderIndicator(
                stepTitle = "03 / IDENTIDAD · PASO 1 DE 2",
                roleText = "Comprador"
            )

            // Headline Title & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Una identidad. Más confianza.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Captura el frente y el reverso de tu INE con buena luz.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            // INE Capture Cards
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Front Capture Section
                    Text(
                        if (front == null) "1. Frente pendiente" else "1. Frente capturado",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (front == null) SecondaryText else ActionGreen
                    )

                    OutlinedButton(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) frontLauncher.launch(null)
                            else { pendingCameraCapture = "front"; cameraPermission.launch(Manifest.permission.CAMERA) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Capturar frente")
                    }

                    // Back Capture Section
                    Text(
                        if (back == null) "2. Reverso pendiente" else "2. Reverso capturado",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (back == null) SecondaryText else ActionGreen
                    )

                    OutlinedButton(
                        onClick = {
                            if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) backLauncher.launch(null)
                            else { pendingCameraCapture = "back"; cameraPermission.launch(Manifest.permission.CAMERA) }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_camera),
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("Capturar reverso")
                    }
                }
            }

            // Instructions Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = ExitColor),
                border = BorderStroke(1.dp, BorderColor)
            ) {
                Text(
                    "Usa el documento original vigente. La app registra las imágenes en Storage privado y envía la solicitud para revisión.",
                    Modifier.padding(16.dp),
                    fontSize = 12.sp,
                    color = PrimaryText
                )
            }

            // Privacy Disclaimer
            Text(
                text = "Al continuar, autorizas la revisión de tu identidad conforme al Aviso de privacidad. No se publica tu documento.",
                fontSize = 11.sp,
                fontWeight = FontWeight.Normal,
                color = SecondaryText,
                textAlign = TextAlign.Center,
                lineHeight = 15.sp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp)
            )

            // INE Animation Card (Restored)
            IneAnimationCard()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
