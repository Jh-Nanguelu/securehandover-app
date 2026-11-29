package com.example.securehandover.features.profile.presentation.screens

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
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.profile.presentation.viewmodel.ProfileViewModel

@Composable
fun PaymentMethodsScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val methods by viewModel.paymentMethods.collectAsState()
    val isLoading by viewModel.paymentMethodsLoading.collectAsState()
    val error by viewModel.paymentMethodsError.collectAsState()
    val deletingId by viewModel.deletingPaymentMethodId.collectAsState()
    var brand by remember { mutableStateOf("") }
    var lastFour by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }

    LaunchedEffect(Unit) { viewModel.loadPaymentMethods() }

    val navItems = listOf(
        BottomNavItem("explorar", "Explorar", painterResource(R.drawable.ic_compass)),
        BottomNavItem("traspasos", "Traspasos", painterResource(R.drawable.ic_handshake)),
        BottomNavItem("publicar", "Publicar", painterResource(R.drawable.ic_plus_circle)),
        BottomNavItem("perfil", "Perfil", painterResource(R.drawable.ic_user_round))
    )

    AppScaffold(showBackButton = true, onBackClick = onBackClick, bottomBar = {
        AppNavigationBar(navItems, "perfil", onNavigateToRoute)
    }) { innerPadding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(innerPadding)
                .verticalScroll(rememberScrollState()).padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Indicator
            ScreenHeaderIndicator(
                stepTitle = "PERFIL / PAGOS",
                showRoleBadge = false
            )

            // Title & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Métodos de pago",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Registro de referencias para ofertas. No procesa ni retiene dinero.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            // Loading and Error States
            if (isLoading) {
                CircularProgressIndicator(color = ActionGreen)
            } else {
                error?.let {
                    Text(
                        text = it,
                        color = RiskText,
                        fontSize = 13.sp
                    )
                }
            }

            // Payment Methods List
            methods.forEach { method ->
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "${method.type.ifBlank { "DEBITO" }} · ${if (method.isDefault) "Predeterminado" else "Guardado"}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ActionGreen
                        )

                        Text(
                            text = "••••  ••••  ••••  ${method.lastFour}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        )

                        Text(
                            text = method.holderName ?: method.cardBrand,
                            fontSize = 13.sp,
                            color = SecondaryText
                        )

                        OutlinedButton(
                            onClick = { viewModel.deletePaymentMethod(method.id) },
                            enabled = deletingId != method.id,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(if (deletingId == method.id) "Eliminando…" else "Eliminar")
                        }
                    }
                }
            }

            if (methods.isEmpty() && !isLoading) {
                Text(
                    text = "Todavía no tienes métodos guardados.",
                    color = SecondaryText,
                    fontSize = 13.sp
                )
            }

            // Add Payment Method Card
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
                    Text(
                        text = "Agregar referencia",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )

                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text("Marca") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = lastFour,
                        onValueChange = { if (it.length <= 4) lastFour = it.filter(Char::isDigit) },
                        label = { Text("Últimos 4 dígitos") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = holderName,
                        onValueChange = { holderName = it },
                        label = { Text("Titular") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = token,
                        onValueChange = { token = it },
                        label = { Text("Referencia/token local") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Button(
                        onClick = { viewModel.addPaymentMethod(token, lastFour, brand, "DEBITO", holderName, methods.isEmpty()) },
                        enabled = token.length >= 4 && lastFour.length == 4 && brand.length >= 2,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = ActionGreen)
                    ) {
                        Text("Guardar método")
                    }

                    Text(
                        text = "Este dato no activa cobros ni escrow. Solo se guarda la referencia permitida por el backend.",
                        fontSize = 11.sp,
                        color = SecondaryText
                    )
                }
            }

            // Return to Profile Button
            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = "Volver al perfil",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
