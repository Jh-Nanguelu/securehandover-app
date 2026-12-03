package com.example.securehandover.features.listing.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import com.example.securehandover.features.auth.data.datasource.AuthRemoteDataSource
import com.example.securehandover.features.listing.domain.usecase.CreateListingUseCase
import com.example.securehandover.features.home.domain.model.Listing
import com.example.securehandover.features.listing.presentation.state.ListingFormState
import com.example.securehandover.features.listing.presentation.state.ListingUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SellerProfile(
    val name: String = "Vendedor",
    val isIdentityVerified: Boolean = false
)

@HiltViewModel
class ListingViewModel @Inject constructor(
    private val createListingUseCase: CreateListingUseCase,
    private val authLocalDataSource: AuthLocalDataSource,
    private val authRemoteDataSource: AuthRemoteDataSource
) : ViewModel() {

    private val _uiState = MutableStateFlow(ListingUiState())
    val uiState: StateFlow<ListingUiState> = _uiState.asStateFlow()

    private val _sellerProfile = MutableStateFlow(SellerProfile())
    val sellerProfile: StateFlow<SellerProfile> = _sellerProfile.asStateFlow()

    private val _myListings = MutableStateFlow<List<Listing>>(emptyList())
    val myListings: StateFlow<List<Listing>> = _myListings.asStateFlow()

    private val _isLoadingMyListings = MutableStateFlow(false)
    val isLoadingMyListings: StateFlow<Boolean> = _isLoadingMyListings.asStateFlow()

    private val _myListingsError = MutableStateFlow<String?>(null)
    val myListingsError: StateFlow<String?> = _myListingsError.asStateFlow()

    init {
        loadSellerProfile()
    }

    private fun loadSellerProfile() {
        viewModelScope.launch {
            try {
                val user = authLocalDataSource.getUser()
                val profile = authRemoteDataSource.getProfile()
                val name = profile?.displayName
                    ?: user?.username?.takeIf { it.isNotBlank() }
                    ?: user?.email?.substringBefore("@")?.takeIf { it.isNotBlank() }
                    ?: "Vendedor"
                val isVerified = profile?.isIdentityVerified ?: false

                _sellerProfile.update {
                    SellerProfile(
                        name = name,
                        isIdentityVerified = isVerified
                    )
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun loadMyListings() {
        viewModelScope.launch {
            _isLoadingMyListings.value = true
            _myListingsError.value = null
            createListingUseCase.getMyListings()
                .onSuccess { _myListings.value = it }
                .onFailure { _myListingsError.value = it.message ?: "No se pudieron cargar tus publicaciones" }
            _isLoadingMyListings.value = false
        }
    }

    fun updateListingStatus(id: String, status: String) {
        viewModelScope.launch {
            _isLoadingMyListings.value = true
            _myListingsError.value = null
            createListingUseCase.updateListingStatus(id, status)
                .onSuccess { loadMyListings() }
                .onFailure { _myListingsError.value = it.message ?: "No se pudo actualizar la publicación" }
            _isLoadingMyListings.value = false
        }
    }

    fun updateTitle(title: String) {
        _uiState.update { it.copy(formState = it.formState.copy(title = title), errorMessage = null) }
    }

    fun updateCategory(category: String) {
        _uiState.update { it.copy(formState = it.formState.copy(category = category), errorMessage = null) }
    }

    fun updateCondition(condition: String) {
        _uiState.update { it.copy(formState = it.formState.copy(condition = condition), errorMessage = null) }
    }

    fun updateDescription(description: String) {
        _uiState.update { it.copy(formState = it.formState.copy(description = description), errorMessage = null) }
    }

    fun updatePrice(priceInput: String) {
        val clean = priceInput.filter { it.isDigit() || it == '.' || it == ',' }
        _uiState.update { it.copy(formState = it.formState.copy(price = clean), errorMessage = null) }
    }

    fun updateLocationZone(locationZone: String) {
        _uiState.update { it.copy(formState = it.formState.copy(locationZone = locationZone), errorMessage = null) }
    }

    fun addPhotoUris(uris: List<Uri>) {
        _uiState.update {
            val currentUris = it.formState.selectedPhotoUris
            val newUris = (currentUris + uris).distinct().take(8)
            it.copy(formState = it.formState.copy(selectedPhotoUris = newUris), errorMessage = null)
        }
    }

    fun removePhotoUri(uri: Uri) {
        _uiState.update {
            val newUris = it.formState.selectedPhotoUris.filter { item -> item != uri }
            it.copy(formState = it.formState.copy(selectedPhotoUris = newUris))
        }
    }

    fun validateForm(): String? {
        val form = _uiState.value.formState
        if (form.title.trim().length < 3) {
            return "El título debe tener al menos 3 caracteres."
        }
        if (form.category.trim().length < 2) {
            return "Selecciona una categoría válida."
        }
        if (form.condition.trim().length < 2) {
            return "Selecciona el estado del artículo."
        }
        if (form.description.trim().length < 10) {
            return "La descripción debe tener al menos 10 caracteres."
        }
        if (form.locationZone.trim().length < 3) {
            return "Agrega una zona aproximada o usa tu ubicación actual."
        }
        val parsedPrice = form.price
            .replace("$", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull() ?: 0.0

        if (parsedPrice <= 0) {
            return "Ingresa un precio mayor a 0 MXN."
        }
        return null
    }

    fun publishListing(onSuccess: () -> Unit) = submitListing(
        status = "active",
        successMessage = "¡Tu anuncio ha sido publicado con éxito!",
        onSuccess = onSuccess
    )

    fun saveDraft(onSuccess: () -> Unit) = submitListing(
        status = "draft",
        successMessage = "Borrador guardado.",
        onSuccess = onSuccess
    )

    private fun submitListing(status: String, successMessage: String, onSuccess: () -> Unit) {
        if (_uiState.value.isLoading || _uiState.value.isSuccess) return

        val validationError = validateForm()
        if (validationError != null) {
            _uiState.update { it.copy(errorMessage = validationError) }
            return
        }

        val form = _uiState.value.formState
        val parsedPrice = form.price
            .replace("$", "")
            .replace(",", "")
            .trim()
            .toDoubleOrNull() ?: 28000.0

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = createListingUseCase(
                title = form.title.trim(),
                category = form.category.trim(),
                condition = form.condition.trim(),
                description = form.description.trim(),
                priceMxn = parsedPrice,
                locationZone = form.locationZone.trim(),
                status = status,
                photoUris = form.selectedPhotoUris
            )

            result.onSuccess {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        isSuccess = true,
                        successMessage = successMessage,
                        formState = ListingFormState()
                    )
                }
                delay(1800)
                onSuccess()
            }.onFailure { error ->
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = error.message ?: "Error al publicar el anuncio"
                    )
                }
            }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }
}
