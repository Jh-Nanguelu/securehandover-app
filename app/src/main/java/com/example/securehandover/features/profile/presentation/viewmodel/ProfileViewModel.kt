package com.example.securehandover.features.profile.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.profile.data.DigitalCertificateDto
import com.example.securehandover.features.profile.data.PaymentMethodDto
import com.example.securehandover.features.profile.data.ProfileRemoteDataSource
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
}
