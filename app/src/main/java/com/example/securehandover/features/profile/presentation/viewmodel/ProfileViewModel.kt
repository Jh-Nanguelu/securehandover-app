package com.example.securehandover.features.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.profile.domain.usecase.*
import com.example.securehandover.features.profile.presentation.state.ProfileUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val getProfileUseCase: GetProfileUseCase,
    private val updateProfileUseCase: UpdateProfileUseCase,
    private val getCertificatesUseCase: GetCertificatesUseCase,
    private val getPaymentMethodsUseCase: GetPaymentMethodsUseCase,
    private val addPaymentMethodUseCase: AddPaymentMethodUseCase,
    private val deletePaymentMethodUseCase: DeletePaymentMethodUseCase,
    private val getPreferencesUseCase: GetPreferencesUseCase,
    private val updatePreferencesUseCase: UpdatePreferencesUseCase,
    private val getFaqsUseCase: GetFaqsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    fun loadProfileOverview() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val profileResult = runCatching { getProfileUseCase() }
            val methodsResult = runCatching { getPaymentMethodsUseCase() }

            _uiState.update { current ->
                current.copy(
                    isLoading = false,
                    profile = profileResult.getOrNull() ?: current.profile,
                    paymentMethods = methodsResult.getOrNull() ?: current.paymentMethods,
                    errorMessage = profileResult.exceptionOrNull()?.message
                )
            }
        }
    }

    fun updateProfile(
        visibleName: String?,
        fullName: String?,
        phone: String?,
        locationZone: String?,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null, successMessage = null) }
            runCatching {
                updateProfileUseCase(visibleName, fullName, phone, locationZone)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        profile = updated,
                        successMessage = "Perfil actualizado correctamente"
                    )
                }
                onSuccess()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSaving = false,
                        errorMessage = e.message ?: "No se pudo actualizar el perfil"
                    )
                }
            }
        }
    }

    fun loadCertificates() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getCertificatesUseCase() }
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, certificates = list) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "No se pudieron cargar tus actas digitales")
                    }
                }
        }
    }

    fun loadPaymentMethods() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getPaymentMethodsUseCase() }
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, paymentMethods = list) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "No se pudieron cargar tus métodos de pago")
                    }
                }
        }
    }

    fun addPaymentMethod(
        token: String,
        lastFour: String,
        brand: String,
        type: String,
        holderName: String?,
        isDefault: Boolean
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching {
                addPaymentMethodUseCase(token, lastFour, brand, type, holderName, isDefault)
                getPaymentMethodsUseCase()
            }.onSuccess { list ->
                _uiState.update { it.copy(isSaving = false, paymentMethods = list) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isSaving = false, errorMessage = e.message ?: "No se pudo guardar el método de pago")
                }
            }
        }
    }

    fun deletePaymentMethod(id: String) {
        if (_uiState.value.deletingPaymentMethodId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(deletingPaymentMethodId = id, errorMessage = null) }
            runCatching {
                deletePaymentMethodUseCase(id)
                getPaymentMethodsUseCase()
            }.onSuccess { list ->
                _uiState.update { it.copy(deletingPaymentMethodId = null, paymentMethods = list) }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        deletingPaymentMethodId = null,
                        errorMessage = e.message ?: "No se pudo eliminar el método de pago"
                    )
                }
            }
        }
    }

    fun loadPreferences() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getPreferencesUseCase() }
                .onSuccess { prefs ->
                    _uiState.update { it.copy(isLoading = false, preferences = prefs) }
                }
                .onFailure { e ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = e.message) }
                }
        }
    }

    fun updatePreferences(
        notificationsEnabled: Boolean,
        publicLocationApprox: Boolean = true,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true, errorMessage = null) }
            runCatching { updatePreferencesUseCase(notificationsEnabled, publicLocationApprox) }
                .onSuccess { prefs ->
                    _uiState.update { it.copy(isSaving = false, preferences = prefs) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSaving = false, errorMessage = e.message ?: "No se pudieron actualizar tus preferencias")
                    }
                }
        }
    }

    fun loadFaqs(category: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getFaqsUseCase(category) }
                .onSuccess { list ->
                    _uiState.update { it.copy(isLoading = false, faqs = list) }
                }
                .onFailure {
                    _uiState.update { it.copy(isLoading = false, faqs = emptyList()) }
                }
        }
    }
}