package com.example.securehandover.features.handovers.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.alerts.ErrorAlert
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.handovers.presentation.viewmodel.HandoverViewModel

@Composable
fun RealHandoversScreen(
    viewModel: HandoverViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onContinueProtocolClick: (String) -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val handovers by viewModel.handovers.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val error by viewModel.error.collectAsState()
    var showCompleted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadHandovers() }

    val navItems = listOf(
        BottomNavItem("explorar", "Explorar", painterResource(R.drawable.ic_compass)),
        BottomNavItem("traspasos", "Traspasos", painterResource(R.drawable.ic_handshake)),
        BottomNavItem("publicar", "Publicar", painterResource(R.drawable.ic_plus_circle)),
        BottomNavItem("perfil", "Perfil", painterResource(R.drawable.ic_user_round))
    )

    AppScaffold(showBackButton = true, onBackClick = onBackClick, bottomBar = {
        AppNavigationBar(navItems, "traspasos", onNavigateToRoute)
    }) { innerPadding ->
        LazyColumn(Modifier.fillMaxSize().padding(innerPadding).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            item { ScreenHeaderIndicator("11 / TRASPASOS", roleText = "Comprador") }
            item { Text("Cada trato, bajo control.", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = PrimaryText) }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(showCompleted == false, onClick = { showCompleted = false }, label = { Text("Activos") })
                    FilterChip(showCompleted, onClick = { showCompleted = true }, label = { Text("Finalizados") })
                }
            }
            if (isLoading) item { CircularProgressIndicator(color = ActionGreen) }
            if (error != null) item { ErrorAlert("No se pudieron cargar", error!!, painterResource(R.drawable.ic_flag)) }

            val visible = handovers.filter { if (showCompleted) it.status == "completed" else it.status != "completed" && it.status != "disputed_frozen" }
            if (!isLoading && visible.isEmpty()) item {
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = SurfaceColor), border = BorderStroke(1.dp, BorderColor)) {
                    Text("No tienes traspasos en esta sección.", Modifier.padding(16.dp), color = SecondaryText)
                }
            }
            items(visible) { handover ->
                Card(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SurfaceColor), border = BorderStroke(1.dp, BorderColor)) {
                    Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(handover.listing?.title ?: "Traspaso", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                        Text("Código ${handover.handoverCode}", fontSize = 12.sp, color = ActionGreen)
                        Text("Estado: ${handover.status}", fontSize = 12.sp, color = SecondaryText)
                        handover.publicMeetingPoint?.let { Text("Punto: ${it.name}", fontSize = 12.sp, color = SecondaryText) }
                        if (!showCompleted) AppButton(
                            text = "Continuar protocolo",
                            onClick = { onContinueProtocolClick(handover.id) },
                            containerColor = ActionGreen,
                            contentColor = SurfaceColor,
                            cornerRadius = 12.dp
                        )
                    }
                }
            }
        }
    }
}
