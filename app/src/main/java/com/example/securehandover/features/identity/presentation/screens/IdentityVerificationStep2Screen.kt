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
import androidx.compose.ui.Modifier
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
import com.example.securehandover.features.identity.presentation.viewmodel.IdentityViewModel
import java.io.ByteArrayOutputStream
import androidx.compose.ui.platform.LocalContext

@Composable
fun IdentityVerificationStep2Screen(
    viewModel: IdentityViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onSubmitted: () -> Unit = {}
) {
    val selfie by viewModel.selfieImage.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val error by viewModel.error.collectAsState()
    val submitted by viewModel.submitted.collectAsState()

    fun Bitmap.asJpeg(): ByteArray = ByteArrayOutputStream().use { stream ->
        compress(Bitmap.CompressFormat.JPEG, 90, stream)
        stream.toByteArray()
    }

    val selfieLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        if (bitmap != null) viewModel.setSelfie(bitmap.asJpeg())
    }

    val context = LocalContext.current
    val cameraPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) selfieLauncher.launch(null)
    }

    LaunchedEffect(submitted) { if (submitted) onSubmitted() }

    AppScaffold(showBackButton = true, onBackClick = onBackClick, bottomBar = {
        GlobalBottomActionBar(
            infoText = if (error != null) error!! else if (submitted) "Solicitud enviada." else "Permite el acceso a la cámara.",
            buttonText = if (isSubmitting) "Enviando…" else if (selfie == null) "Capturar selfie" else "Enviar a revisión",
            onButtonClick = {
                if (selfie == null) {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
                        selfieLauncher.launch(null)
                    } else {
                        cameraPermission.launch(Manifest.permission.CAMERA)
                    }
                } else {
                    viewModel.submit()
                }
            }
        )
    }) { innerPadding ->
        Column(Modifier.fillMaxSize().padding(innerPadding).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            ScreenHeaderIndicator("04 / IDENTIDAD · PASO 2 DE 2", roleText = "Comprador")
            Text("Confirma que eres tú.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
            Text("Toma una selfie en vivo con buena iluminación y sin lentes oscuros.", fontSize = 13.sp, color = SecondaryText)

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SurfaceColor), border = BorderStroke(1.dp, BorderColor)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(if (selfie == null) "Selfie pendiente" else "Selfie capturada", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = if (selfie == null) SecondaryText else ActionGreen)
                    OutlinedButton(onClick = {
                        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) selfieLauncher.launch(null)
                        else cameraPermission.launch(Manifest.permission.CAMERA)
                    }, modifier = Modifier.fillMaxWidth(), enabled = !isSubmitting) {
                        Icon(painterResource(R.drawable.ic_camera), null, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(8.dp)); Text("Abrir cámara")
                    }
                }
            }

            Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = ExitColor), border = BorderStroke(1.dp, BorderColor)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("¿Qué sucede después?", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                    Text("Las imágenes se suben a Supabase Storage privado y la solicitud queda en estado “in_review”. No se considera verificada hasta que el backend reporte is_verified=true.", fontSize = 12.sp, color = SecondaryText)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
