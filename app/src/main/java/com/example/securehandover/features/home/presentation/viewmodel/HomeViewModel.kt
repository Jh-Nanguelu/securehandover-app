package com.example.securehandover.features.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import com.example.securehandover.features.home.data.datasource.HomeRemoteDataSource
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.home.domain.usecase.GetListingsUseCase
import com.example.securehandover.features.home.presentation.state.HomeUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getListingsUseCase: GetListingsUseCase,
    private val localDataSource: AuthLocalDataSource,
    private val remoteDataSource: HomeRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _selectedListing = MutableStateFlow<Listing?>(null)
    val selectedListing: StateFlow<Listing?> = _selectedListing.asStateFlow()

    private val _isDetailLoading = MutableStateFlow(false)
    val isDetailLoading: StateFlow<Boolean> = _isDetailLoading.asStateFlow()

    private val _detailError = MutableStateFlow<String?>(null)
    val detailError: StateFlow<String?> = _detailError.asStateFlow()

    private val _favoriteIds = MutableStateFlow<Set<String>>(emptySet())
    val favoriteIds = _favoriteIds.asStateFlow()

    private var searchJob: Job? = null

    init {
        loadListings()
    }

    fun loadListings(
        category: String = _uiState.value.selectedCategory,
        search: String = _uiState.value.searchQuery
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = getListingsUseCase(category = category, search = search)
            result.onSuccess { listings ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        listings = listings,
                        selectedCategory = category,
                        searchQuery = search
                    )
                }
                _favoriteIds.value = listings.mapNotNull { listing ->
                    listing.id.takeIf { localDataSource.isFavorite(it) }
                }.toSet()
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
        loadListings(category = category)
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(350)
            loadListings(search = query)
        }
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
