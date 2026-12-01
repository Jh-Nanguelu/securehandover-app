package com.example.securehandover.features.home.presentation.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.securehandover.R
import com.example.securehandover.core.components.headers.ScreenHeaderIndicator
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.home.presentation.components.*
import com.example.securehandover.features.home.presentation.viewmodel.HomeViewModel
import kotlinx.coroutines.launch

private val HOME_CATEGORIES = listOf(
    "Todo", "Favoritos", "Fotografía", "Tecnología", "Colección", "Moda", "Hogar", "Deportes", "Otros"
)

@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = hiltViewModel(),
    onProductClick: (String) -> Unit = {},
    onBackClick: () -> Unit = {}
) {
    val context = LocalContext.current
    val homeUiState by homeViewModel.uiState.collectAsState()
    val favoriteIds by homeViewModel.favoriteIds.collectAsState()

    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    var searchBarOffsetY by remember { mutableIntStateOf(0) }
    var showFilterDialog by remember { mutableStateOf(false) }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            homeViewModel.syncDeviceLocationIfNeeded(forceRefresh = true)
        }
    }

    LaunchedEffect(Unit) {
        homeViewModel.loadListings()
        val hasFine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val hasCoarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (hasFine || hasCoarse) {
            homeViewModel.syncDeviceLocationIfNeeded(forceRefresh = false)
        } else if (homeUiState.currentLocationZone.isNullOrBlank()) {
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    val displayProducts = remember(homeUiState.listings, favoriteIds, homeUiState.selectedCategory) {
        val filtered = if (homeUiState.selectedCategory == "Favoritos") {
            homeUiState.listings.filter { favoriteIds.contains(it.id) }
        } else {
            homeUiState.listings
        }

        filtered.map { listing ->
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
        showBackButton = true,
        onBackClick = onBackClick
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(scrollState)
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
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        val hasPermission = ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.ACCESS_COARSE_LOCATION
                        ) == PackageManager.PERMISSION_GRANTED
                        if (hasPermission) {
                            homeViewModel.syncDeviceLocationIfNeeded(forceRefresh = true)
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_map_pin),
                    contentDescription = null,
                    tint = ActionGreen,
                    modifier = Modifier.size(16.dp)
                )

                Text(
                    text = homeUiState.currentLocationZone ?: "Activar ubicación actual",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = PrimaryText
                )

                if (homeUiState.isResolvingLocation) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(14.dp),
                        color = ActionGreen,
                        strokeWidth = 2.dp
                    )
                }
            }

            OutlinedTextField(
                value = homeUiState.searchQuery,
                onValueChange = homeViewModel::onSearchQueryChanged,
                modifier = Modifier
                    .fillMaxWidth()
                    .onGloballyPositioned { coordinates ->
                        searchBarOffsetY = coordinates.positionInParent().y.toInt()
                    }
                    .onFocusChanged { focusState ->
                        if (focusState.isFocused) {
                            coroutineScope.launch {
                                scrollState.animateScrollTo(searchBarOffsetY)
                            }
                        }
                    },
                singleLine = true,
                leadingIcon = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_search),
                        contentDescription = null,
                        tint = SecondaryText
                    )
                },
                trailingIcon = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (homeUiState.searchQuery.isNotEmpty()) {
                            TextButton(
                                onClick = { homeViewModel.clearSearch() },
                                contentPadding = PaddingValues(horizontal = 6.dp)
                            ) {
                                Text(
                                    text = "Limpiar",
                                    fontSize = 11.sp,
                                    color = SecondaryText
                                )
                            }
                        }

                        Surface(
                            onClick = { showFilterDialog = true },
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White,
                            border = BorderStroke(1.dp, BorderColor),
                            modifier = Modifier
                                .padding(end = 6.dp)
                                .size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_menu_filter),
                                    contentDescription = "Filtrar",
                                    tint = ActionGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                },
                placeholder = {
                    Text(
                        text = "Buscar artículos, cámaras, tecnología...",
                        color = SecondaryText,
                        fontSize = 13.sp
                    )
                },
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ActionGreen,
                    unfocusedBorderColor = BorderColor,
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedTextColor = PrimaryText,
                    unfocusedTextColor = PrimaryText
                )
            )

            if (showFilterDialog) {
                AlertDialog(
                    onDismissRequest = { showFilterDialog = false },
                    containerColor = Color.White,
                    titleContentColor = PrimaryText,
                    textContentColor = PrimaryText,
                    shape = RoundedCornerShape(18.dp),
                    title = {
                        Text(
                            text = "Filtrar por categoría",
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = PrimaryText
                        )
                    },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            HOME_CATEGORIES.forEach { cat ->
                                val isSelected = cat == homeUiState.selectedCategory
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            if (isSelected) ActionGreen.copy(alpha = 0.08f) else Color.White
                                        )
                                        .clickable {
                                            homeViewModel.onCategorySelected(cat)
                                            showFilterDialog = false
                                        }
                                        .padding(vertical = 10.dp, horizontal = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = cat,
                                        fontSize = 14.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) ActionGreen else PrimaryText
                                    )
                                    if (isSelected) {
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
                            Text(
                                text = "Limpiar filtros",
                                color = ActionGreen,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showFilterDialog = false }) {
                            Text(
                                text = "Cerrar",
                                color = SecondaryText,
                                fontWeight = FontWeight.Medium
                            )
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
                    text = if (homeUiState.selectedCategory == "Favoritos") "Tus favoritos" else "Cerca de ti",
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
                                text = when {
                                    homeUiState.selectedCategory == "Favoritos" ->
                                        "Aún no tienes publicaciones favoritas"
                                    homeUiState.searchQuery.isNotBlank() ->
                                        "No encontramos resultados para \"${homeUiState.searchQuery}\""
                                    else ->
                                        "No hay publicaciones en esta categoría"
                                },
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = PrimaryText
                            )
                            Text(
                                text = if (homeUiState.selectedCategory == "Favoritos") {
                                    "Toca el corazón en cualquier artículo para guardarlo aquí."
                                } else {
                                    "Intenta con otro término o publica tu propio artículo."
                                },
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