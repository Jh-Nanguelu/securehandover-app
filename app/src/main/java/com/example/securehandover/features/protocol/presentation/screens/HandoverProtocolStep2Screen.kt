package com.example.securehandover.features.protocol.presentation.screens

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
import com.example.securehandover.features.identity.presentation.components.SelfiePreviewCard
import com.example.securehandover.features.protocol.presentation.components.*
import com.example.securehandover.features.protocol.presentation.viewmodel.ProtocolViewModel

@Composable
fun HandoverProtocolStep2Screen(
    handoverId: String,
    viewModel: ProtocolViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueClick: () -> Unit = {},
    onReportFreezeClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    var showFreezeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(handoverId) {
        viewModel.loadHandover(handoverId)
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
                    infoText = uiState.errorMessage ?: "Confirma que el artículo fue inspeccionado físicamente.",
                    buttonText = if (uiState.isSubmitting) "Registrando…" else "Aprobar inspección",
                    onButtonClick = { viewModel.confirmInspection(handoverId, onContinueClick) }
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
                stepTitle = "07 / PROTOCOLO DE ENTREGA",
                roleText = uiState.handover?.roleLabel ?: "Comprador"
            )

            ProtocolProgressBar(activeStep = 2)

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Autorización del vendedor.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )
                Text(
                    text = "El vendedor confirma la entrega en persona mientras revisas el estado físico del artículo.",
                    fontSize = 13.sp,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            ProtocolProductHeaderCard(
                handover = uiState.handover,
                formattedAmount = uiState.formattedAgreedAmount
            )

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(ExitColor)
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_shield_check),
                        contentDescription = null,
                        tint = ActionGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Ubicación confirmada en ${uiState.handover?.meetingPoint?.name ?: "punto seguro"}",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionGreen
                    )
                }
            }

            SelfiePreviewCard()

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
                            text = "Autorización biométrica única",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActionGreen
                        )
                        val sellerName = uiState.handover?.sellerName ?: "el vendedor"
                        Text(
                            text = "Solo $sellerName puede validar la entrega. Su identidad está cotejada con su INE verificado.",
                            fontSize = 12.sp,
                            color = ActionGreen,
                            lineHeight = 16.sp
                        )
                    }
                }
            }

            Text(
                text = "Mantengan la ubicación activa durante todo el protocolo de entrega.",
                fontSize = 12.sp,
                color = SecondaryText,
                lineHeight = 16.sp
            )

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}