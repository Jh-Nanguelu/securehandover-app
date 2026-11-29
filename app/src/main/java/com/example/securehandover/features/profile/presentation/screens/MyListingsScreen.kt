package com.example.securehandover.features.profile.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import coil.compose.AsyncImage
import com.example.securehandover.R
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.components.buttons.AppButton
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.listing.presentation.viewmodel.ListingViewModel

@Composable
fun MyListingsScreen(
    viewModel: ListingViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onPreviewClick: (String) -> Unit = {},
    onEditDraftClick: () -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val listings by viewModel.myListings.collectAsState()
    val isLoading by viewModel.isLoadingMyListings.collectAsState()
    val errorMessage by viewModel.myListingsError.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadMyListings()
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
                currentRoute = "perfil",
                onNavigate = onNavigateToRoute
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Header Indicator
            ScreenHeaderIndicator(
                stepTitle = "PERFIL / ANUNCIOS",
                showRoleBadge = false
            )

            // Title & Subtitle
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

            when {
                isLoading -> CircularProgressIndicator(color = ActionGreen)
                errorMessage != null -> Text(errorMessage.orEmpty(), color = RiskText, fontSize = 13.sp)
                listings.isEmpty() -> Text(
                    text = "Todavía no tienes publicaciones.",
                    fontSize = 13.sp,
                    color = SecondaryText
                )
                else -> listings.forEach { listing ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
                        border = BorderStroke(1.dp, BorderColor),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxWidth().height(180.dp)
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
                                        contentScale = androidx.compose.ui.layout.ContentScale.Crop
                                    )
                                }
                            }

                            Text(listing.title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = PrimaryText)
                            Text("$${listing.priceMxn.toInt()} MXN", fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = PrimaryText)
                            AppStatusTag(
                                text = listing.status.replaceFirstChar { it.uppercase() },
                                containerColor = ExitColor,
                                contentColor = ActionGreen,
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
                                        val nextStatus = if (listing.status == "active") "archived" else "active"
                                        viewModel.updateListingStatus(listing.id, nextStatus)
                                    },
                                    modifier = Modifier.fillMaxWidth().height(44.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimaryText)
                                ) {
                                    Text(
                                        when (listing.status) {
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

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
