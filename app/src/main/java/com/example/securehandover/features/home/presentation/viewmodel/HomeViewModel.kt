package com.example.securehandover.features.home.presentation.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.home.data.datasource.HomeLocalDataSource
import com.example.securehandover.features.home.data.datasource.HomeRemoteDataSource
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.home.domain.usecase.GetListingsUseCase
import com.example.securehandover.features.home.presentation.state.HomeUiState
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import javax.inject.Inject
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class HomeViewModel @Inject constructor(
    @ApplicationContext private val appContext: Context,
    private val getListingsUseCase: GetListingsUseCase,
    private val localDataSource: HomeLocalDataSource,
    private val remoteDataSource: HomeRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        HomeUiState(
            currentLocationZone = localDataSource.getSavedLocationZone()
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _selectedListing = MutableStateFlow<Listing?>(null)
    val selectedListing: StateFlow<Listing?> = _selectedListing.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    private val _detailError = MutableStateFlow<String?>(null)
    val detailError: StateFlow<String?> = _detailError.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds: StateFlow<Set<String>> = _favoriteIds.asStateFlow()

    private var searchJob: Job? = null

    init {
        viewModelScope.launch {
            _favoriteIds.value = localDataSource.getUserFavoriteIds()
        }
        loadListings()
    }

    fun loadListings(
        category: String = _uiState.value.selectedCategory,
        search: String = _uiState.value.searchQuery
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val backendCategory = if (category == "Favoritos") "Todo" else category
            val result = getListingsUseCase(category = backendCategory, search = search)
            result.onSuccess { listings ->
                _favoriteIds.value = localDataSource.getUserFavoriteIds()
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        listings = listings,
                        selectedCategory = category,
                        searchQuery = search
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al cargar publicaciones"
                    )
                }
            }
        }
    }

    fun onCategorySelected(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        loadListings(category = category, search = _uiState.value.searchQuery)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350.milliseconds)
            loadListings(category = _uiState.value.selectedCategory, search = query)
        }
    }

    fun clearSearch() {
        searchJob?.cancel()
        _uiState.update { it.copy(searchQuery = "") }
        loadListings(category = _uiState.value.selectedCategory, search = "")
    }

    @SuppressLint("MissingPermission")
    fun syncDeviceLocationIfNeeded(forceRefresh: Boolean = false) {
        if (_uiState.value.isResolvingLocation) return

        viewModelScope.launch {
            _uiState.update { it.copy(isResolvingLocation = true) }
            try {
                val fusedClient = LocationServices.getFusedLocationProviderClient(appContext)
                val location = suspendCancellableCoroutine { cont ->
                    val cts = CancellationTokenSource()
                    fusedClient.getCurrentLocation(
                        Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                        cts.token
                    ).addOnSuccessListener { loc ->
                        if (cont.isActive) cont.resume(loc)
                    }.addOnFailureListener {
                        if (cont.isActive) cont.resume(null)
                    }
                    cont.invokeOnCancellation { cts.cancel() }
                }

                if (location != null) {
                    val savedCoords = localDataSource.getSavedLocationCoords()
                    val savedZone = localDataSource.getSavedLocationZone()

                    val movedSignificantly = if (savedCoords != null) {
                        val results = FloatArray(1)
                        Location.distanceBetween(
                            savedCoords.first,
                            savedCoords.second,
                            location.latitude,
                            location.longitude,
                            results
                        )
                        results[0] > 500f
                    } else {
                        true
                    }

                    if (forceRefresh || savedZone.isNullOrBlank() || movedSignificantly) {
                        val resolvedZone = reverseGeocodeZone(location.latitude, location.longitude)
                        if (!resolvedZone.isNullOrBlank()) {
                            localDataSource.saveLocation(
                                zone = resolvedZone,
                                lat = location.latitude,
                                lng = location.longitude
                            )
                            _uiState.update { it.copy(currentLocationZone = resolvedZone) }
                        }
                    } else {
                        _uiState.update { it.copy(currentLocationZone = savedZone) }
                    }
                }
            } finally {
                _uiState.update { it.copy(isResolvingLocation = false) }
            }
        }
    }

    @Suppress("DEPRECATION")
    private suspend fun reverseGeocodeZone(lat: Double, lng: Double): String? =
        withContext(Dispatchers.IO) {
            runCatching {
                val geocoder = Geocoder(appContext, Locale("es", "MX"))
                val addresses = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    suspendCancellableCoroutine { cont ->
                        geocoder.getFromLocation(lat, lng, 1) { list ->
                            if (cont.isActive) cont.resume(list)
                        }
                    }
                } else {
                    geocoder.getFromLocation(lat, lng, 1)
                }

                val addr = addresses?.firstOrNull() ?: return@runCatching null
                val neighborhood = addr.subLocality ?: addr.thoroughfare
                val city = addr.locality ?: addr.subAdminArea ?: addr.adminArea
                listOfNotNull(neighborhood, city)
                    .distinct()
                    .joinToString(", ")
                    .ifBlank { null }
            }.getOrNull()
        }

    fun loadListingById(id: String) {
        viewModelScope.launch {
            _isDetailLoading.value = true
            _detailError.value = null
            _selectedListing.value = null
            getListingsUseCase.getListingById(id)
                .onSuccess { listing ->
                    _selectedListing.value = listing
                    if (listing == null) _detailError.value = "No se encontró esta publicación."
                }
                .onFailure { error ->
                    _detailError.value = error.message ?: "No se pudo cargar la publicación."
                }
            _isDetailLoading.value = false
        }
    }

    fun toggleFavorite(listingId: String) {
        viewModelScope.launch {
            val isFavorite = localDataSource.toggleFavorite(listingId)
            _favoriteIds.update { current ->
                if (isFavorite) current + listingId else current - listingId
            }
        }
    }

    fun askQuestion(listingId: String, question: String, onResult: (String?) -> Unit) {
        viewModelScope.launch {
            runCatching { remoteDataSource.askQuestion(listingId, question) }
                .onSuccess {
                    loadListingById(listingId)
                    onResult(null)
                }
                .onFailure { onResult(it.message ?: "No se pudo enviar la pregunta") }
        }
    }
}