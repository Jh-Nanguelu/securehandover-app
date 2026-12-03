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
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.inputs.AppTextField
import com.example.securehandover.core.components.inputs.LocationZoneField
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.auth.presentation.viewmodel.AuthViewModel

@Composable
fun EditProfileScreen(
    viewModel: AuthViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onSaveChangesClick: (String, String) -> Unit = { _, _ -> },
    onCancelClick: () -> Unit = onBackClick
) {
    val userProfile by viewModel.userProfile.collectAsState()
    var nameInput by remember { mutableStateOf("") }
    var zoneInput by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.loadProfile()
    }

    LaunchedEffect(userProfile) {
        userProfile?.let {
            if (nameInput.isEmpty()) nameInput = it.displayName
            if (zoneInput.isEmpty()) zoneInput = it.locationZone.orEmpty()
        }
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "PERFIL / EDICIÓN",
                showRoleBadge = false
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Editar perfil",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Solo los datos que otras personas necesitan ver.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            // Campo 1: Nombre visible
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Nombre visible",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )
                AppTextField(
                    value = nameInput,
                    onValueChange = { nameInput = it },
                    label = "",
                    placeholder = "Tu nombre público",
                    supportingText = "Así te verán compradores y vendedores."
                )
            }

            // Campo 2: Zona con sugerencias reales de Maps y GPS
            LocationZoneField(
                value = zoneInput,
                onValueChange = { zoneInput = it },
                label = "Zona",
                placeholder = "Escribe tu colonia, municipio o ciudad",
                helperText = "Muestra la zona, no tu dirección exacta."
            )

            // Tarjeta informativa de identidad
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                border = BorderStroke(1.dp, BorderColor),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Tu identidad no cambia aquí",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    Text(
                        text = "El nombre de tu documento y tu validación se mantienen protegidos.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText,
                        lineHeight = 16.sp
                    )
                }
            }

            // Botones de acción
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppButton(
                    text = "Guardar cambios",
                    onClick = {
                        isSaving = true
                        viewModel.updateProfile(nameInput.trim(), "", zoneInput.trim()) {
                            isSaving = false
                            onSaveChangesClick(nameInput, zoneInput)
                        }
                    },
                    isLoading = isSaving,
                    iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                    containerColor = ActionGreen,
                    contentColor = SurfaceColor,
                    cornerRadius = 14.dp,
                    height = 50.dp
                )

                OutlinedButton(
                    onClick = onCancelClick,
                    enabled = !isSaving,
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
                        text = "Cancelar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}