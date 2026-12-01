package com.example.securehandover.features.listing.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.alerts.ErrorAlert
import com.example.securehandover.core.components.alerts.TrustAlert
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.listing.presentation.components.PreviewPhotoItem
import com.example.securehandover.features.listing.presentation.viewmodel.ListingViewModel

@Composable
fun ListingPreviewScreen(
    viewModel: ListingViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPublishSuccess: () -> Unit = {},
    onEditClick: () -> Unit = onBackClick
) {
    val uiState by viewModel.uiState.collectAsState()
    val sellerProfile by viewModel.sellerProfile.collectAsState()
    val form = uiState.formState

    val title = form.title.ifBlank { "Sony α7 IV · solo cuerpo" }
    val price = remember(form.price) {
        when {
            form.price.isBlank() -> "$28,000 MXN"
            form.price.contains("MXN") -> form.price
            else -> "$${form.price} MXN"
        }
    }
    val condition = form.condition.ifBlank { "Muy buen estado" }
    val category = form.category.ifBlank { "Tecnología" }
    val locationZone = form.locationZone.ifBlank { "Roma Norte, CDMX" }
    val description = form.description.ifBlank {
        "Artículo en muy buen estado. Puedes revisar su funcionamiento durante la entrega."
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
                stepTitle = "PUBLICAR | VISTA PREVIA",
                showRoleBadge = false
            )

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Así se verá tu anuncio.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Borrador de ejemplo - todavía no es público.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            if (uiState.successMessage != null) {
                TrustAlert(
                    title = "Anuncio listo",
                    message = uiState.successMessage.orEmpty(),
                    iconPainter = painterResource(id = R.drawable.ic_badge_check)
                )
            }

            if (uiState.errorMessage != null) {
                ErrorAlert(
                    title = "No se pudo publicar",
                    message = uiState.errorMessage.orEmpty(),
                    iconPainter = painterResource(id = R.drawable.ic_flag)
                )
            }

            if (form.selectedPhotoUris.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = form.selectedPhotoUris,
                        key = { it.toString() }
                    ) { uri ->
                        PreviewPhotoItem(uri = uri)
                    }
                }
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color(0xFFE2DDD7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_camera),
                        contentDescription = null,
                        tint = SecondaryText.copy(alpha = 0.4f),
                        modifier = Modifier.size(56.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )

                Text(
                    text = price,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                AppStatusTag(
                    text = condition,
                    containerColor = Resume,
                    contentColor = SecondaryText
                )

                Text(
                    text = "$locationZone · $category",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText
                )
            }

            Text(
                text = description,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal,
                color = SecondaryText,
                lineHeight = 18.sp
            )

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
                    Text(
                        text = "${sellerProfile.name} · vendedor",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = PrimaryText
                    )

                    AppStatusTag(
                        text = if (sellerProfile.isIdentityVerified) "Identidad verificada" else "Identidad pendiente",
                        iconPainter = painterResource(
                            id = if (sellerProfile.isIdentityVerified) R.drawable.ic_badge_check else R.drawable.ic_lock_keyhole
                        ),
                        containerColor = if (sellerProfile.isIdentityVerified) ExitColor else Resume,
                        contentColor = if (sellerProfile.isIdentityVerified) ActionGreen else SecondaryText
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                AppButton(
                    text = "Publicar anuncio",
                    onClick = { viewModel.publishListing(onSuccess = onPublishSuccess) },
                    enabled = !uiState.isSuccess,
                    isLoading = uiState.isLoading,
                    iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                    containerColor = ActionGreen,
                    contentColor = SurfaceColor,
                    cornerRadius = 14.dp
                )

                OutlinedButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, BorderColor),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText)
                ) {
                    Text(
                        text = "Volver a editar",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}