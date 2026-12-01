package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.securehandover.R
import com.example.securehandover.core.components.alerts.ErrorAlert
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.listing.presentation.viewmodel.ListingViewModel

private fun mapListingStatusLabel(status: String): String = when (status.lowercase()) {
    "active" -> "Activa"
    "draft" -> "Borrador"
    "archived" -> "Archivada"
    "sold" -> "Vendida"
    "reserved" -> "Reservada"
    else -> status.replaceFirstChar { it.uppercase() }
}

@Composable
fun MyListingsScreen(
    viewModel: ListingViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPreviewClick: (String) -> Unit = {}
) {
    val listings by viewModel.myListings.collectAsState()
    val isLoading by viewModel.isLoadingMyListings.collectAsState()
    val errorMessage by viewModel.myListingsError.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMyListings()
    }

    AppScaffold(
        showBackButton = true,
        onBackClick = onBackClick
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            item(key = "header") {
                ScreenHeaderIndicator(
                    stepTitle = "PERFIL / ANUNCIOS",
                    showRoleBadge = false
                )
            }

            item(key = "title") {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Mis publicaciones",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText,
                        lineHeight = 30.sp
                    )

                    Text(
                        text = "Tus anuncios y borradores, sin complicaciones.",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText,
                        lineHeight = 18.sp
                    )
                }
            }

            when {
                isLoading && listings.isEmpty() -> {
                    item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(140.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(color = ActionGreen)
                        }
                    }
                }

                errorMessage != null -> {
                    item(key = "error") {
                        ErrorAlert(
                            title = "No se pudieron cargar",
                            message = errorMessage.orEmpty(),
                            iconPainter = painterResource(id = R.drawable.ic_flag)
                        )
                    }
                }

                listings.isEmpty() -> {
                    item(key = "empty") {
                        Text(
                            text = "Todavía no tienes publicaciones.",
                            fontSize = 13.sp,
                            color = SecondaryText
                        )
                    }
                }

                else -> {
                    items(
                        items = listings,
                        key = { it.id }
                    ) { listing ->
                        val isActive = listing.status.equals("active", ignoreCase = true)

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                            border = BorderStroke(1.dp, BorderColor),
                            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFE2DDD7)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    val imageUrl = listing.imageUrls.firstOrNull()
                                    if (imageUrl.isNullOrBlank()) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_camera),
                                            contentDescription = null,
                                            tint = SecondaryText.copy(alpha = 0.4f),
                                            modifier = Modifier.size(48.dp)
                                        )
                                    } else {
                                        AsyncImage(
                                            model = imageUrl,
                                            contentDescription = listing.title,
                                            modifier = Modifier.fillMaxSize(),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                }

                                Text(
                                    text = listing.title,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = PrimaryText
                                )

                                Text(
                                    text = "$${listing.priceMxn.toInt()} MXN",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryText
                                )

                                AppStatusTag(
                                    text = mapListingStatusLabel(listing.status),
                                    containerColor = if (isActive) ExitColor else Resume,
                                    contentColor = if (isActive) ActionGreen else SecondaryText,
                                    cornerRadius = 8.dp
                                )

                                AppButton(
                                    text = "Ver publicación",
                                    onClick = { onPreviewClick(listing.id) },
                                    iconPainter = painterResource(id = R.drawable.ic_arrow_rigth),
                                    containerColor = ActionGreen,
                                    contentColor = SurfaceColor,
                                    cornerRadius = 10.dp,
                                    height = 44.dp
                                )

                                if (listing.status in setOf("active", "archived", "draft")) {
                                    OutlinedButton(
                                        onClick = {
                                            val nextStatus = if (isActive) "archived" else "active"
                                            viewModel.updateListingStatus(listing.id, nextStatus)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(44.dp),
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, BorderColor),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText)
                                    ) {
                                        Text(
                                            text = when (listing.status) {
                                                "active" -> "Desactivar publicación"
                                                "archived" -> "Reactivar publicación"
                                                else -> "Publicar borrador"
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item(key = "bottom_spacer") {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}