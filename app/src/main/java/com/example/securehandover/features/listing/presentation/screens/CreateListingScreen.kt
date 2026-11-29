package com.example.securehandover.features.listing.presentation.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.securehandover.R
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.core.ui.util.CurrentLocationButton
import com.example.securehandover.features.listing.presentation.viewmodel.ListingViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateListingScreen(
    viewModel: ListingViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPreviewClick: () -> Unit = {},
    onSaveDraftClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val form = uiState.formState

    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isConditionDropdownExpanded by remember { mutableStateOf(false) }

    val categoriesList = listOf("Fotografía", "Tecnología", "Colección", "Moda", "Hogar", "Deportes", "Otros")
    val conditionsList = listOf("Excelente estado", "Como nuevo", "Muy buen estado", "Buen estado", "Con detalles de uso")

    // Photo Picker Launcher
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addPhotoUris(uris)
        }
    }

    val navItems = listOf(
        BottomNavItem(
            route = "explorar",
            label = "Explorar",
            selectedIcon = painterResource(id = R.drawable.ic_compass)
        ),
        BottomNavItem(
            route = "traspasos",
            label = "Traspasos",
            selectedIcon = painterResource(id = R.drawable.ic_handshake)
        ),
        BottomNavItem(
            route = "publicar",
            label = "Publicar",
            selectedIcon = painterResource(id = R.drawable.ic_plus_circle)
        ),
        BottomNavItem(
            route = "perfil",
            label = "Perfil",
            selectedIcon = painterResource(id = R.drawable.ic_user_round)
        )
    )

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick,
        bottomBar = {
            AppNavigationBar(
                items = navItems,
                currentRoute = "publicar",
                onNavigate = onNavigateToRoute
            )
        }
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
            // Header Indicator
            ScreenHeaderIndicator(
                stepTitle = "12 / PUBLICAR",
                roleText = "Vendedor"
            )

            // Title & Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Dale una segunda historia.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Describe tu artículo y encuentra un trato seguro cerca de ti.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            // Error Alert Banner if any validation/API error
            if (uiState.errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Risk.copy(alpha = 0.15f))
                        .border(BorderStroke(1.dp, RiskText), RoundedCornerShape(12.dp))
                        .padding(14.dp)
                ) {
                    Text(
                        text = uiState.errorMessage ?: "",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = RiskText
                    )
                }
            }

            // Photo Upload Card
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
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = null,
                        tint = PrimaryText,
                        modifier = Modifier.size(24.dp)
                    )

                    Text(
                        text = "Añadir fotos del artículo",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    Text(
                        text = "Agrega de 1 a 8 fotos: frente, detalles y accesorios. Usa imágenes reales y bien iluminadas.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText,
                        lineHeight = 16.sp
                    )

                    // Selected Photo Thumbnails Carousel with Real Bitmaps
                    if (form.selectedPhotoUris.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(form.selectedPhotoUris) { uri ->
                                PhotoThumbnailItem(
                                    uri = uri,
                                    onRemove = { viewModel.removePhotoUri(uri) }
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderColor),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_plus_circle),
                                contentDescription = null,
                                tint = ActionGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (form.selectedPhotoUris.isEmpty()) "Seleccionar fotos" else "Agregar más fotos (${form.selectedPhotoUris.size}/8)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // Form Field 1: Título del anuncio
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Título del anuncio",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )
                CustomInputField(
                    value = form.title,
                    onValueChange = { viewModel.updateTitle(it) },
                    placeholder = "Ej. Sony α7 IV · solo cuerpo"
                )
                Text(
                    text = "Incluye marca, modelo y qué vendes.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            // Form Field 2: Categoría (Dropdown Menu)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Categoría",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

                ExposedDropdownMenuBox(
                    expanded = isCategoryDropdownExpanded,
                    onExpandedChange = { isCategoryDropdownExpanded = !isCategoryDropdownExpanded }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceColor)
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = form.category.ifBlank { "Selecciona una categoría" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = if (form.category.isBlank()) SecondaryText else ActionGreen
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_down),
                                contentDescription = "Desplegar",
                                tint = PrimaryText,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    ExposedDropdownMenu(
                        expanded = isCategoryDropdownExpanded,
                        onDismissRequest = { isCategoryDropdownExpanded = false },
                        containerColor = SurfaceColor
                    ) {
                        categoriesList.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option, fontSize = 13.sp, color = PrimaryText) },
                                onClick = {
                                    viewModel.updateCategory(option)
                                    isCategoryDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Fotografía, tecnología o colección.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            // Form Field 3: Estado del artículo (Dropdown Menu)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Estado del artículo",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

                ExposedDropdownMenuBox(
                    expanded = isConditionDropdownExpanded,
                    onExpandedChange = { isConditionDropdownExpanded = !isConditionDropdownExpanded }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(SurfaceColor)
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = form.condition.ifBlank { "Selecciona su estado" },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Normal,
                                color = if (form.condition.isBlank()) SecondaryText else ActionGreen
                            )
                            Icon(
                                painter = painterResource(id = R.drawable.ic_chevron_down),
                                contentDescription = "Desplegar",
                                tint = PrimaryText,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }

                    ExposedDropdownMenu(
                        expanded = isConditionDropdownExpanded,
                        onDismissRequest = { isConditionDropdownExpanded = false },
                        containerColor = SurfaceColor
                    ) {
                        conditionsList.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(text = option, fontSize = 13.sp, color = PrimaryText) },
                                onClick = {
                                    viewModel.updateCondition(option)
                                    isConditionDropdownExpanded = false
                                }
                            )
                        }
                    }
                }

                Text(
                    text = "Describe con veracidad las señales de uso.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            // Form Field 4: Descripción
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Descripción",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )
                CustomInputField(
                    value = form.description,
                    onValueChange = { viewModel.updateDescription(it) },
                    placeholder = "Cuéntanos sobre tu artículo (mínimo 10 caracteres)"
                )
                Text(
                    text = "Incluye funcionamiento, accesorios y detalles.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            // Form Field 5: Precio · MXN (Numeric Keyboard)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Precio · MXN",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )
                CustomInputField(
                    value = form.price,
                    onValueChange = { viewModel.updatePrice(it) },
                    placeholder = "Ej. 28,900",
                    keyboardType = KeyboardType.Number
                )
                Text(
                    text = "El comprador podrá enviarte una oferta.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            // Form Field 6: Ubicación aproximada
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Ubicación aproximada",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )
                CustomInputField(
                    value = form.locationZone,
                    onValueChange = { viewModel.updateLocationZone(it) },
                    placeholder = "Escribe tu zona aproximada"
                )
                CurrentLocationButton(onLocationResolved = viewModel::updateLocationZone)
                Text(
                    text = "No publiques tu domicilio exacto.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            // Security Banner Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(TrustGreen)
                    .padding(18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Tu seguridad empieza aquí.",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White
                    )

                    Text(
                        text = "Elige un punto público para la entrega. Tu identidad debe estar verificada antes de concretar el traspaso.",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = TextOnboarding,
                        lineHeight = 16.sp
                    )
                }
            }

            // Action Buttons Area (always visible thanks to imePadding)
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        val validationError = viewModel.validateForm()
                        if (validationError != null) {
                            viewModel.publishListing { }
                        } else {
                            onPreviewClick()
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ActionGreen,
                        contentColor = SurfaceColor
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = "Vista previa del anuncio",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            painter = painterResource(id = R.drawable.ic_arrow_rigth),
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                OutlinedButton(
                    onClick = { viewModel.saveDraft(onSaveDraftClick) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText)
                ) {
                    Text(
                        text = "Guardar borrador",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Text(
                    text = "Revisa las fotos y los datos antes de publicar.",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PhotoThumbnailItem(
    uri: Uri,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(80.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(Resume)
            .border(BorderStroke(1.5.dp, ActionGreen), RoundedCornerShape(12.dp)),
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = uri,
            contentDescription = "Foto seleccionada",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        // Close Button
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(4.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(RiskText)
                .clickable { onRemove() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "×",
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun CustomInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(SurfaceColor)
            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            textStyle = LocalTextStyle.current.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = ActionGreen
            ),
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            modifier = Modifier.fillMaxWidth(),
            decorationBox = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text = placeholder,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText
                    )
                }
                innerTextField()
            }
        )
    }
}
