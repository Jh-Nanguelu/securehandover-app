package com.example.securehandover.features.protocol.presentation.screens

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
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolSharedViewModel

@Composable
fun HandoverCertificateScreen(
    handoverId: String = "",
    viewModel: ProtocolSharedViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onReturnHomeClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var rating by remember { mutableIntStateOf(5) }
    var ratingComment by remember { mutableStateOf("") }

    LaunchedEffect(handoverId) {
        viewModel.loadCertificateData(handoverId)
    }

    val counterpartName = uiState.handover?.counterpartName ?: "la contraparte"
    val sellerName = uiState.handover?.sellerName ?: "el vendedor"
    val certificateCode = uiState.certificate?.certificateCode
        ?: uiState.handover?.handoverCode
        ?: "HD-CERT-MX"

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            GlobalBottomActionBar(
                infoText = uiState.errorMessage ?: "Gracias por formar parte de un trato seguro.",
                buttonText = if (uiState.isSubmitting) "Guardando…" else "Volver al inicio",
                onButtonClick = {
                    viewModel.submitReview(
                        handoverId = handoverId,
                        rating = rating,
                        comment = ratingComment.trim().ifBlank { null },
                        onCompleted = onReturnHomeClick
                    )
                }
            )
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
                stepTitle = "10 / ACTA DIGITAL Y CALIFICACIÓN",
                roleText = uiState.handover?.roleLabel ?: "Comprador"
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
                        modifier = Modifier.size(48.dp)
                    )

                    Text(
                        text = "Entrega certificada exitosamente",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "El pago de ${uiState.formattedAgreedAmount} ha sido liberado a $sellerName.",
                        fontSize = 13.sp,
                        color = SecondaryText,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(2.dp))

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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Evidencia registrada en el acta",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    listOf(
                        "Identidad de partes verificadas",
                        "Ubicación GPS en punto acordado",
                        "Inspección y autorización confirmadas",
                        "Evidencia fotográfica cifrada",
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
                    Text(
                        text = "¿Cómo fue tu experiencia con $counterpartName?",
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
                                    .size(28.dp)
                                    .clickable { rating = starIndex }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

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
                                color = ActionGreen
                            ),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            decorationBox = { innerTextField ->
                                if (ratingComment.isEmpty()) {
                                    Text(
                                        text = "Escribe un comentario público opcional...",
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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}