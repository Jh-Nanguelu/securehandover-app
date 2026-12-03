package com.example.securehandover.features.protocol.presentation.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.bars.GlobalBottomActionBar
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.protocol.presentation.components.SummaryInfoRow
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolSharedViewModel
import java.util.Locale

@Composable
fun HandoverCertificateScreen(
    handoverId: String = "",
    viewModel: ProtocolSharedViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onReturnHomeClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsState()
    val certificate = uiState.certificate

    var rating by remember { mutableIntStateOf(5) }
    var ratingComment by remember { mutableStateOf("") }
    var pdfStatusMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(handoverId) {
        viewModel.loadCertificateData(handoverId)
    }

    val existingMyReview = certificate?.myReview
    val counterpartReview = certificate?.counterpartReview
    val counterpartName = certificate?.counterpartName ?: "la contraparte"
    val sellerName = certificate?.sellerName ?: "el vendedor"
    val buyerName = certificate?.buyerName ?: "el comprador"
    val certificateCode = certificate?.certificateCode?.ifBlank { null } ?: "HD-CERT-MX"
    val certificateHash = certificate?.certificateHash.orEmpty()
    val formattedAmount = remember(certificate?.agreedAmount) {
        val amount = certificate?.agreedAmount ?: 0.0
        if (amount > 0.0) {
            "$${String.format(Locale.US, "%,.2f", amount)} MXN"
        } else {
            uiState.formattedAgreedAmount
        }
    }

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
                        ?: pdfStatusMessage
                        ?: uiState.infoMessage
                        ?: "Entrega certificada. Puedes descargar tu acta en PDF.",
                    buttonText = when {
                        uiState.isSubmitting -> "Procesando…"
                        existingMyReview != null -> "Volver al inicio"
                        else -> "Enviar calificación y salir"
                    },
                    onButtonClick = {
                        if (existingMyReview != null) {
                            onReturnHomeClick()
                        } else {
                            viewModel.submitReview(
                                handoverId = handoverId,
                                rating = rating,
                                comment = ratingComment.trim().ifBlank { null },
                                onCompleted = onReturnHomeClick
                            )
                        }
                    }
                )

                OutlinedButton(
                    onClick = {
                        viewModel.exportCertificatePdf { savedPdf ->
                            pdfStatusMessage = "Acta guardada en Descargas como ${savedPdf.fileName}"
                            runCatching {
                                val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                    setDataAndType(savedPdf.uri, "application/pdf")
                                    addFlags(
                                        Intent.FLAG_GRANT_READ_URI_PERMISSION or
                                                Intent.FLAG_ACTIVITY_NEW_TASK
                                    )
                                }
                                context.startActivity(viewIntent)
                            }
                        }
                    },
                    enabled = certificate != null && !uiState.isSubmitting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 12.dp)
                        .height(46.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderColor)
                ) {
                    Text(
                        text = if (uiState.isSubmitting) "Generando PDF…" else "Descargar acta PDF",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "10 / ACTA DIGITAL Y CALIFICACIÓN",
                roleText = certificate?.viewerRole ?: "Participante"
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(ExitColor)
                    .border(BorderStroke(1.5.dp, ActionGreen), RoundedCornerShape(22.dp))
                    .padding(20.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield_check),
                        contentDescription = "Éxito",
                        tint = ActionGreen,
                        modifier = Modifier.size(44.dp)
                    )

                    Text(
                        text = "Entrega certificada exitosamente",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "El pago de $formattedAmount ha sido liberado a $sellerName.",
                        fontSize = 13.sp,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(SurfaceColor)
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(8.dp))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = "Acta Digital #$certificateCode",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActionGreen
                        )
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Detalles y evidencia del acta",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    SummaryInfoRow("Producto", certificate?.listingTitle ?: "Artículo")
                    SummaryInfoRow("Vendedor", sellerName)
                    SummaryInfoRow("Comprador", buyerName)
                    SummaryInfoRow(
                        "Encuentro",
                        certificate?.meetingPlaceName?.ifBlank { null } ?: "Punto seguro"
                    )

                    val lat = certificate?.meetingLat
                    val lng = certificate?.meetingLng
                    if (lat != null && lng != null) {
                        SummaryInfoRow(
                            "Coordenadas GPS",
                            String.format(Locale.US, "%.5f, %.5f", lat, lng)
                        )
                    }

                    HorizontalDivider(color = BorderColor)

                    val evidenceCount = certificate?.evidencePhotos?.size ?: 0
                    listOf(
                        "Identidad de partes verificadas",
                        "Ubicación GPS en punto acordado",
                        "Inspección y autorización confirmadas",
                        "Evidencia fotográfica ($evidenceCount fotos adjuntas)",
                        "Firma de voz del comprador registrada"
                    ).forEach { proofItem ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = proofItem,
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_badge_check),
                                contentDescription = "Verificado",
                                tint = ActionGreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    if (certificateHash.isNotBlank()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Resume)
                                .padding(10.dp)
                        ) {
                            Text(
                                text = "HUELLA SHA-256:\n${certificateHash.take(36)}…",
                                fontSize = 10.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (existingMyReview != null) {
                        Text(
                            text = "Tu calificación a $counterpartName",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryText
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (1..5).forEach { starIndex ->
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_star),
                                    contentDescription = null,
                                    tint = if (starIndex <= existingMyReview.rating) ActionGreen else BorderColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                        if (!existingMyReview.comment.isNullOrBlank()) {
                            Text(
                                text = "«${existingMyReview.comment}»",
                                fontSize = 12.sp,
                                color = SecondaryText,
                                textAlign = TextAlign.Center
                            )
                        }
                    } else {
                        Text(
                            text = "Califica tu experiencia con $counterpartName",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PrimaryText,
                            textAlign = TextAlign.Center
                        )

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            (1..5).forEach { starIndex ->
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_star),
                                    contentDescription = "Estrella $starIndex",
                                    tint = if (starIndex <= rating) ActionGreen else BorderColor,
                                    modifier = Modifier
                                        .size(30.dp)
                                        .clickable { rating = starIndex }
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Resume)
                                .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            BasicTextField(
                                value = ratingComment,
                                onValueChange = { ratingComment = it },
                                textStyle = LocalTextStyle.current.copy(
                                    fontSize = 12.sp,
                                    color = PrimaryText
                                ),
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                decorationBox = { innerTextField ->
                                    if (ratingComment.isEmpty()) {
                                        Text(
                                            text = "Escribe un comentario opcional sobre $counterpartName...",
                                            fontSize = 12.sp,
                                            color = SecondaryText
                                        )
                                    }
                                    innerTextField()
                                }
                            )
                        }
                    }
                }
            }

            if (counterpartReview != null) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                    border = BorderStroke(1.dp, BorderColor),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "$counterpartName te calificó",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryText
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                (1..5).forEach { idx ->
                                    Icon(
                                        painter = painterResource(id = R.drawable.ic_star),
                                        contentDescription = null,
                                        tint = if (idx <= counterpartReview.rating) ActionGreen else BorderColor,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                        if (!counterpartReview.comment.isNullOrBlank()) {
                            Text(
                                text = "«${counterpartReview.comment}»",
                                fontSize = 12.sp,
                                color = SecondaryText
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}