package com.example.securehandover.features.listing.presentation.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.alerts.ErrorAlert
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.inputs.AppTextField
import com.example.securehandover.core.components.inputs.LocationZoneField
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.listing.presentation.components.ListingDropdownField
import com.example.securehandover.features.listing.presentation.components.PhotoThumbnailItem
import com.example.securehandover.features.listing.presentation.viewmodel.ListingViewModel

private val LISTING_CATEGORIES = listOf(
    "Fotografía", "Tecnología", "Colección", "Moda", "Hogar", "Deportes", "Otros"
)

private val LISTING_CONDITIONS = listOf(
    "Excelente estado", "Como nuevo", "Muy buen estado", "Buen estado", "Con detalles de uso"
)

@Composable
fun CreateListingScreen(
    viewModel: ListingViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPreviewClick: () -> Unit = {},
    onSaveDraftClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val form = uiState.formState

    var isCategoryDropdownExpanded by remember { mutableStateOf(false) }
    var isConditionDropdownExpanded by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 8)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addPhotoUris(uris)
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
                stepTitle = "12 / PUBLICAR",
                roleText = "Vendedor"
            )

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

            if (uiState.errorMessage != null) {
                ErrorAlert(
                    title = "Revisa la publicación",
                    message = uiState.errorMessage.orEmpty(),
                    iconPainter = painterResource(id = R.drawable.ic_flag)
                )
            }

            // Tarjeta de fotos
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

                    if (form.selectedPhotoUris.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(
                                items = form.selectedPhotoUris,
                                key = { it.toString() }
                            ) { uri ->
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
                                text = if (form.selectedPhotoUris.isEmpty()) {
                                    "Seleccionar fotos"
                                } else {
                                    "Agregar más fotos (${form.selectedPhotoUris.size}/8)"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }
            }

            // 1. Título del anuncio
            AppTextField(
                value = form.title,
                onValueChange = viewModel::updateTitle,
                label = "Título del anuncio",
                placeholder = "Ej. Sony α7 IV · solo cuerpo",
                supportingText = "Incluye marca, modelo y qué vendes."
            )

            // 2. Categoría
            ListingDropdownField(
                label = "Categoría",
                selectedValue = form.category,
                placeholder = "Selecciona una categoría",
                helperText = "Fotografía, tecnología o colección.",
                options = LISTING_CATEGORIES,
                expanded = isCategoryDropdownExpanded,
                onExpandedChange = { isCategoryDropdownExpanded = it },
                onOptionSelected = viewModel::updateCategory
            )

            // 3. Estado del artículo
            ListingDropdownField(
                label = "Estado del artículo",
                selectedValue = form.condition,
                placeholder = "Selecciona su estado",
                helperText = "Describe con veracidad las señales de uso.",
                options = LISTING_CONDITIONS,
                expanded = isConditionDropdownExpanded,
                onExpandedChange = { isConditionDropdownExpanded = it },
                onOptionSelected = viewModel::updateCondition
            )

            // 4. Descripción
            AppTextField(
                value = form.description,
                onValueChange = viewModel::updateDescription,
                label = "Descripción",
                placeholder = "Cuéntanos sobre tu artículo (mínimo 10 caracteres)",
                supportingText = "Incluye funcionamiento, accesorios y detalles.",
                singleLine = false
            )

            // 5. Precio · MXN
            AppTextField(
                value = form.price,
                onValueChange = viewModel::updatePrice,
                label = "Precio · MXN",
                placeholder = "Ej. 28,900",
                supportingText = "El comprador podrá enviarte una oferta.",
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            // 6. Ubicación aproximada dinámica con Google Maps Geocoder + GPS
            LocationZoneField(
                value = form.locationZone,
                onValueChange = viewModel::updateLocationZone
            )

            // Banner de seguridad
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

            // Botones de acción
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppButton(
                    text = "Vista previa del anuncio",
                    onClick = {
                        val validationError = viewModel.validateForm()
                        if (validationError != null) {
                            viewModel.publishListing { }
                        } else {
                            onPreviewClick()
                        }
                    },
                    isLoading = uiState.isLoading,
                    iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                    containerColor = ActionGreen,
                    contentColor = SurfaceColor,
                    cornerRadius = 14.dp
                )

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