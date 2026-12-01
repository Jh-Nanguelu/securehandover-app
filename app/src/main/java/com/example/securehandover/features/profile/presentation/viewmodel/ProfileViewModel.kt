package com.example.securehandover.features.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.profile.data.DigitalCertificateDto
import com.example.securehandover.features.profile.data.FaqDto
import com.example.securehandover.features.profile.data.PaymentMethodDto
import com.example.securehandover.features.profile.data.ProfileRemoteDataSource
import com.example.securehandover.features.profile.data.UserPreferencesDto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val remoteDataSource: ProfileRemoteDataSource
) : ViewModel() {
    private val _certificates = MutableStateFlow<List<DigitalCertificateDto>>(emptyList())
    val certificates = _certificates.asStateFlow()

    private val _certificatesLoading = MutableStateFlow(false)
    val certificatesLoading = _certificatesLoading.asStateFlow()

    private val _certificatesError = MutableStateFlow<String?>(null)
    val certificatesError = _certificatesError.asStateFlow()

    private val _paymentMethods = MutableStateFlow<List<PaymentMethodDto>>(emptyList())
    val paymentMethods = _paymentMethods.asStateFlow()

    private val _paymentMethodsLoading = MutableStateFlow(false)
    val paymentMethodsLoading = _paymentMethodsLoading.asStateFlow()

    private val _paymentMethodsError = MutableStateFlow<String?>(null)
    val paymentMethodsError = _paymentMethodsError.asStateFlow()

    private val _deletingPaymentMethodId = MutableStateFlow<String?>(null)
    val deletingPaymentMethodId = _deletingPaymentMethodId.asStateFlow()

    private val _preferences = MutableStateFlow<UserPreferencesDto?>(null)
    val preferences = _preferences.asStateFlow()

    private val _preferencesLoading = MutableStateFlow(false)
    val preferencesLoading = _preferencesLoading.asStateFlow()

    private val _preferencesError = MutableStateFlow<String?>(null)
    val preferencesError = _preferencesError.asStateFlow()

    private val _faqs = MutableStateFlow<List<FaqDto>>(emptyList())
    val faqs = _faqs.asStateFlow()

    private val _faqsLoading = MutableStateFlow(false)
    val faqsLoading = _faqsLoading.asStateFlow()

    fun loadCertificates() {
        viewModelScope.launch {
            _certificatesLoading.value = true
            _certificatesError.value = null
            runCatching { remoteDataSource.getCertificates() }
                .onSuccess { _certificates.value = it }
                .onFailure { _certificatesError.value = it.message ?: "No se pudieron cargar tus actas digitales" }
            _certificatesLoading.value = false
        }
    }

    fun loadPaymentMethods() {
        viewModelScope.launch {
            _paymentMethodsLoading.value = true
            _paymentMethodsError.value = null
            runCatching { remoteDataSource.getPaymentMethods() }
                .onSuccess { _paymentMethods.value = it }
                .onFailure { _paymentMethodsError.value = it.message ?: "No se pudieron cargar tus métodos de pago" }
            _paymentMethodsLoading.value = false
        }
    }

    fun deletePaymentMethod(id: String) {
        if (_deletingPaymentMethodId.value != null) return
        viewModelScope.launch {
            _deletingPaymentMethodId.value = id
            _paymentMethodsError.value = null
            runCatching { remoteDataSource.deletePaymentMethod(id) }
                .onSuccess { loadPaymentMethods() }
                .onFailure { _paymentMethodsError.value = it.message ?: "No se pudo eliminar el método de pago" }
            _deletingPaymentMethodId.value = null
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
            _paymentMethodsLoading.value = true
            _paymentMethodsError.value = null
            runCatching {
                remoteDataSource.addPaymentMethod(token, lastFour, brand, type, holderName, isDefault)
            }.onSuccess {
                loadPaymentMethods()
            }.onFailure {
                _paymentMethodsError.value = it.message ?: "No se pudo guardar el método de pago"
            }
            _paymentMethodsLoading.value = false
        }
    }

    fun loadPreferences() {
        viewModelScope.launch {
            _preferencesLoading.value = true
            _preferencesError.value = null
            runCatching { remoteDataSource.getPreferences() }
                .onSuccess { _preferences.value = it }
                .onFailure { _preferencesError.value = it.message }
            _preferencesLoading.value = false
        }
    }

    fun updatePreferences(notificationsEnabled: Boolean, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            _preferencesLoading.value = true
            _preferencesError.value = null
            runCatching { remoteDataSource.updatePreferences(notificationsEnabled) }
                .onSuccess {
                    _preferences.value = it
                    onSuccess()
                }
                .onFailure { _preferencesError.value = it.message ?: "No se pudieron actualizar tus preferencias" }
            _preferencesLoading.value = false
        }
    }

    fun loadFaqs(category: String? = null) {
        viewModelScope.launch {
            _faqsLoading.value = true
            runCatching { remoteDataSource.getFaqs(category) }
                .onSuccess { _faqs.value = it }
                .onFailure { _faqs.value = emptyList() }
            _faqsLoading.value = false
        }
    }
}
