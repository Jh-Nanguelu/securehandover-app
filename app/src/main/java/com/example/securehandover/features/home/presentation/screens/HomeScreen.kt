package com.example.securehandover.features.home.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.BottomNavItem
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.core.ui.util.CurrentLocationButton
import com.example.securehandover.features.auth.presentation.viewmodel.AuthViewModel
import com.example.securehandover.features.home.presentation.components.*
import com.example.securehandover.features.home.presentation.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: AuthViewModel? = null,
    homeViewModel: HomeViewModel = hiltViewModel(),
    onBackClick: () -> Unit = {},
    onLogoutClick: () -> Unit = {},
    onProductClick: (String) -> Unit = {},
    onNavigateToRoute: (String) -> Unit = {}
) {
    val homeUiState by homeViewModel.uiState.collectAsState()
    var currentZone by remember { mutableStateOf<String?>(null) }
    val categories = listOf("Todo", "Fotografía", "Tecnología", "Colección")

    val favoriteIds by homeViewModel.favoriteIds.collectAsState()

    val displayProducts = homeUiState.listings.map { listing ->
        ProductItem(
            id = listing.id,
            title = listing.title,
            price = "$${listing.priceMxn.toInt()} MXN",
            condition = listing.condition.ifBlank { "Excelente estado" },
            locationDistance = listing.locationZone,
            isVerified = listing.seller?.isIdentityVerified ?: true,
            imageUrl = listing.imageUrls.firstOrNull(),
            placeholderColor = Color(0xFFE2DDD7),
            isFavorite = favoriteIds.contains(listing.id),
        )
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
                currentRoute = "explorar",
                onNavigate = onNavigateToRoute
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Screen indicator and role badge
            com.example.securehandover.core.components.headers.ScreenHeaderIndicator(
                stepTitle = "01 / MERCADO LOCAL",
                roleText = "Comprador"
            )

            // Headline Title and Subtitle
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Valor real. Trato seguro.",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText,
                    lineHeight = 30.sp
                )

                Text(
                    text = "Encuentra lo que buscas, con identidad verificada y entrega certificada.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    color = SecondaryText,
                    lineHeight = 18.sp
                )
            }

            // Location Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_map_pin),
                    contentDescription = null,
                    tint = ActionGreen,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = currentZone ?: "Ubicación aproximada sin configurar",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

            }

            CurrentLocationButton(onLocationResolved = { currentZone = it })

            // Search Bar
            OutlinedTextField(
                value = homeUiState.searchQuery,
                onValueChange = homeViewModel::onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), null, tint = SecondaryText) },
                trailingIcon = { Icon(painterResource(R.drawable.ic_menu_filter), null, tint = PrimaryText) },
                placeholder = { Text("Cámaras, tecnología y más", color = SecondaryText) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ActionGreen,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = SurfaceColor,
                    unfocusedContainerColor = SurfaceColor
                )
            )

            // Category Chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(categories) { category ->
                    CategoryChip(
                        text = category,
                        isSelected = category == homeUiState.selectedCategory,
                        onClick = { homeViewModel.onCategorySelected(category) }
                    )
                }
            }

            // Error Banner if API error occurs
            if (homeUiState.errorMessage != null) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(Risk.copy(alpha = 0.15f))
                        .border(BorderStroke(1.dp, RiskText), RoundedCornerShape(14.dp))
                        .padding(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = homeUiState.errorMessage ?: "",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = RiskText,
                            modifier = Modifier.weight(1f)
                        )

                        TextButton(onClick = { homeViewModel.loadListings() }) {
                            Text(
                                text = "Reintentar",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = ActionGreen
                            )
                        }
                    }
                }
            }

            // Trust Alert Banner
            TrustBanner()

            // Catalog Section Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cerca de ti",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

                if (homeUiState.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = ActionGreen,
                        strokeWidth = 2.5.dp
                    )
                } else {
                    Text(
                        text = "Precios en MXN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Normal,
                        color = SecondaryText
                    )
                }
            }

            // Loading / Empty / Catalog Grid States
            when {
                homeUiState.isLoading && displayProducts.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = ActionGreen)
                    }
                }
                displayProducts.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(Resume)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No hay publicaciones en esta categoría",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryText
                            )
                            Text(
                                text = "Intenta seleccionar otra categoría o publica tu propio artículo.",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Normal,
                                color = SecondaryText
                            )
                        }
                    }
                }
                else -> {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        displayProducts.chunked(2).forEach { rowProducts ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                rowProducts.forEach { product ->
                                    ProductCard(
                                        product = product,
                                        onClick = { onProductClick(product.id) },
                                        onFavoriteToggle = { listingId -> homeViewModel.toggleFavorite(listingId) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (rowProducts.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }

            // Pro Subscription Banner
            ProBanner()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
