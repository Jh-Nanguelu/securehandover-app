package com.example.securehandover.features.protocol.presentation.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.domain.usecase.GetProtocolHandoverUseCase
import com.example.securehandover.features.protocol.domain.usecase.ValidateProtocolGpsUseCase
import com.example.securehandover.features.protocol.presentation.state.Step1GpsUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtocolStep1GpsViewModel @Inject constructor(
    private val getProtocolHandoverUseCase: GetProtocolHandoverUseCase,
    private val validateProtocolGpsUseCase: ValidateProtocolGpsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(Step1GpsUiState())
    val uiState: StateFlow<Step1GpsUiState> = _uiState.asStateFlow()

    fun loadHandover(handoverId: String) {
        if (handoverId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { getProtocolHandoverUseCase(handoverId) }
                .onSuccess { handover ->
                    _uiState.update { it.copy(isLoading = false, handover = handover) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, errorMessage = e.message ?: "No se pudo cargar el traspaso")
                    }
                }
        }
    }

    fun updateLocalDistance(userLat: Double, userLng: Double) {
        val point = _uiState.value.handover?.meetingPoint ?: return
        val results = FloatArray(1)
        Location.distanceBetween(userLat, userLng, point.lat, point.lng, results)
        _uiState.update { it.copy(distanceMeters = results[0].toInt()) }
    }

    fun validateGps(
        handoverId: String,
        latitude: Double,
        longitude: Double,
        onBothArrived: () -> Unit
    ) {
        updateLocalDistance(latitude, longitude)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                val bothArrived = validateProtocolGpsUseCase(handoverId, latitude, longitude)
                val refreshed = getProtocolHandoverUseCase(handoverId)
                bothArrived to refreshed
            }.onSuccess { (bothArrived, refreshed) ->
                val ready = bothArrived || refreshed.currentStep >= 2
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        handover = refreshed,
                        infoMessage = if (ready) {
                            "Ambos confirmaron su llegada al punto seguro."
                        } else {
                            "Tu ubicación fue validada. Esperando a que la contraparte llegue al punto."
                        }
                    )
                }
                if (ready) onBothArrived()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.message ?: "No se pudo validar el GPS")
                }
            }
        }
    }
}