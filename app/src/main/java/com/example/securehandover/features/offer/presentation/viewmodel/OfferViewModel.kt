package com.example.securehandover.features.offer.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.offer.data.OfferRemoteDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class OfferViewModel @Inject constructor(
    private val remoteDataSource: OfferRemoteDataSource
) : ViewModel() {
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _success = MutableStateFlow(false)
    val success = _success.asStateFlow()

    fun submit(listingId: String, offerAmount: Double, paymentMethod: String) {
        if (listingId.isBlank() || offerAmount <= 0) {
            _error.value = "Selecciona un anuncio e introduce una oferta válida."
            return
        }
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { remoteDataSource.createOffer(listingId, offerAmount, paymentMethod) }
                .onSuccess { _success.value = true }
                .onFailure { _error.value = it.message ?: "No se pudo enviar la oferta" }
            _isLoading.value = false
        }
    }
}
