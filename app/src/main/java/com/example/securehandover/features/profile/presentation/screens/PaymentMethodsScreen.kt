package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.alerts.ErrorAlert
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.inputs.AppTextField
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.profile.domain.model.PaymentMethod
import com.example.securehandover.features.profile.presentation.viewmodel.ProfileViewModel

@Composable
fun PaymentMethodsScreen(
    viewModel: ProfileViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val methods = uiState.paymentMethods
    val isLoading = uiState.isLoading
    val isSaving = uiState.isSaving
    val error = uiState.errorMessage
    val deletingId = uiState.deletingPaymentMethodId

    LaunchedEffect(Unit) {
        viewModel.loadPaymentMethods()
    }

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "PERFIL / PAGOS",
                showRoleBadge = false
            )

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

            if (isLoading && methods.isEmpty()) {
                CircularProgressIndicator(color = ActionGreen)
            }

            if (error != null) {
                ErrorAlert(
                    title = "Ocurrió un problema",
                    message = error,
                    iconPainter = painterResource(id = R.drawable.ic_flag)
                )
            }

            methods.forEach { method ->
                PaymentMethodItemCard(
                    method = method,
                    isDeleting = deletingId == method.id,
                    onDeleteClick = { viewModel.deletePaymentMethod(method.id) }
                )
            }

            if (methods.isEmpty() && !isLoading) {
                Text(
                    text = "Todavía no tienes métodos guardados.",
                    color = SecondaryText,
                    fontSize = 13.sp
                )
            }

            AddPaymentMethodCard(
                isSaving = isSaving,
                isFirstMethod = methods.isEmpty(),
                onSaveMethod = { token, lastFour, brand, type, holderName, isDefault ->
                    viewModel.addPaymentMethod(
                        token = token,
                        lastFour = lastFour,
                        brand = brand,
                        type = type,
                        holderName = holderName,
                        isDefault = isDefault
                    )
                }
            )

            OutlinedButton(
                onClick = onBackClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceColor,
                    contentColor = PrimaryText
                )
            ) {
                Text(
                    text = "Volver al perfil",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PaymentMethodItemCard(
    method: PaymentMethod,
    isDeleting: Boolean,
    onDeleteClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppStatusTag(
                text = "${method.type.ifBlank { "DEBITO" }} · ${if (method.isDefault) "Predeterminado" else "Guardado"}",
                containerColor = if (method.isDefault) ExitColor else Resume,
                contentColor = if (method.isDefault) ActionGreen else SecondaryText,
                cornerRadius = 8.dp
            )

            Text(
                text = "••••  ••••  ••••  ${method.lastFour}",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )

            Text(
                text = method.holderName?.takeIf { it.isNotBlank() } ?: method.cardBrand,
                fontSize = 13.sp,
                color = SecondaryText
            )

            OutlinedButton(
                onClick = onDeleteClick,
                enabled = !isDeleting,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = RiskText)
            ) {
                Text(
                    text = if (isDeleting) "Eliminando…" else "Eliminar",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
private fun AddPaymentMethodCard(
    isSaving: Boolean,
    isFirstMethod: Boolean,
    onSaveMethod: (
        token: String,
        lastFour: String,
        brand: String,
        type: String,
        holderName: String?,
        isDefault: Boolean
    ) -> Unit
) {
    var selectedType by remember { mutableStateOf("DEBITO") }
    var brand by remember { mutableStateOf("") }
    var lastFour by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf("") }
    var token by remember { mutableStateOf("") }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("DEBITO" to "Débito", "CREDITO" to "Crédito").forEach { (typeValue, label) ->
                    val isSelected = selectedType == typeValue
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedType = typeValue },
                        label = { Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ExitColor,
                            selectedLabelColor = ActionGreen
                        )
                    )
                }
            }

            AppTextField(
                value = brand,
                onValueChange = { brand = it },
                label = "Marca",
                placeholder = "Ej. Visa, Mastercard"
            )

            AppTextField(
                value = lastFour,
                onValueChange = { if (it.length <= 4) lastFour = it.filter(Char::isDigit) },
                label = "Últimos 4 dígitos",
                placeholder = "Ej. 4242",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            AppTextField(
                value = holderName,
                onValueChange = { holderName = it },
                label = "Titular",
                placeholder = "Nombre en la tarjeta"
            )

            AppTextField(
                value = token,
                onValueChange = { token = it },
                label = "Referencia/token local",
                placeholder = "Mínimo 4 caracteres"
            )

            AppButton(
                text = if (isSaving) "Guardando…" else "Guardar método",
                onClick = {
                    onSaveMethod(
                        token.trim(),
                        lastFour,
                        brand.trim(),
                        selectedType,
                        holderName.trim().ifBlank { null },
                        isFirstMethod
                    )
                    brand = ""
                    lastFour = ""
                    holderName = ""
                    token = ""
                },
                enabled = !isSaving &&
                        token.trim().length >= 4 &&
                        lastFour.length == 4 &&
                        brand.trim().length >= 2,
                containerColor = ActionGreen,
                contentColor = SurfaceColor,
                cornerRadius = 14.dp,
                height = 50.dp
            )

            Text(
                text = "Este dato no activa cobros ni escrow. Solo se guarda la referencia permitida por el backend.",
                fontSize = 11.sp,
                color = SecondaryText
            )
        }
    }
}