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
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.core.ui.util.CurrentLocationButton
import com.example.securehandover.features.home.presentation.components.*
import com.example.securehandover.features.home.presentation.viewmodel.HomeViewModel

private val HOME_CATEGORIES = listOf(
    "Todo", "Fotografía", "Tecnología", "Colección", "Moda", "Hogar", "Deportes", "Otros"
)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    onProductClick: (String) -> Unit = {}
) {
    val homeUiState by homeViewModel.uiState.collectAsState()
    val favoriteIds by homeViewModel.favoriteIds.collectAsState()

    var currentZone by remember { mutableStateOf<String?>(null) }
    var showFilterDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        homeViewModel.loadListings()
    }

    val displayProducts = remember(homeUiState.listings, favoriteIds) {
        homeUiState.listings.map { listing ->
            ProductItem(
                id = listing.id,
                title = listing.title,
                price = "$${listing.priceMxn.toInt()} MXN",
                condition = listing.condition.ifBlank { "Excelente estado" },
                locationDistance = listing.locationZone,
                isVerified = listing.seller?.isIdentityVerified ?: true,
                imageUrl = listing.imageUrls.firstOrNull(),
                placeholderColor = Color(0xFFE2DDD7),
                isFavorite = favoriteIds.contains(listing.id)
            )
        }
    }

    AppScaffold(
        showBackButton = true
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ScreenHeaderIndicator(
                stepTitle = "01 / MERCADO LOCAL",
                roleText = "Comprador"
            )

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

            OutlinedTextField(
                value = homeUiState.searchQuery,
                onValueChange = homeViewModel::onSearchQueryChanged,
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                leadingIcon = { Icon(painterResource(R.drawable.ic_search), null, tint = SecondaryText) },
                trailingIcon = {
                    IconButton(onClick = { showFilterDialog = true }) {
                        Icon(painterResource(R.drawable.ic_menu_filter), "Filtrar", tint = ActionGreen)
                    }
                },
                placeholder = { Text("Cámaras, tecnología y más", color = SecondaryText) },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ActionGreen,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = SurfaceColor,
                    unfocusedContainerColor = SurfaceColor
                )
            )

            if (showFilterDialog) {
                AlertDialog(
                    onDismissRequest = { showFilterDialog = false },
                    title = { Text("Filtrar por categoría", fontWeight = FontWeight.Bold) },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HOME_CATEGORIES.forEach { cat ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            homeViewModel.onCategorySelected(cat)
                                            showFilterDialog = false
                                        }
                                        .padding(vertical = 8.dp, horizontal = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 14.sp,
                                        fontWeight = if (cat == homeUiState.selectedCategory) FontWeight.Bold else FontWeight.Normal,
                                        color = if (cat == homeUiState.selectedCategory) ActionGreen else PrimaryText
                                    )
                                    if (cat == homeUiState.selectedCategory) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_badge_check),
                                            contentDescription = null,
                                            tint = ActionGreen,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    },
                    confirmButton = {
                        TextButton(onClick = {
                            homeViewModel.onCategorySelected("Todo")
                            showFilterDialog = false
                        }) {
                            Text("Limpiar filtros", color = ActionGreen)
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showFilterDialog = false }) {
                            Text("Cerrar")
                        }
                    }
                )
            }

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(
                    items = HOME_CATEGORIES,
                    key = { it }
                ) { category ->
                    CategoryChip(
                        text = category,
                        isSelected = category == homeUiState.selectedCategory,
                        onClick = { homeViewModel.onCategorySelected(category) }
                    )
                }
            }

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

            TrustBanner()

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

            ProBanner()

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}