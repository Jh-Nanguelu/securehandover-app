package com.example.securehandover.features.protocol.presentation.viewmodel

import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import com.example.securehandover.features.protocol.presentation.state.ProtocolUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtocolViewModel @Inject constructor(
    private val repository: ProtocolRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProtocolUiState())
    val uiState: StateFlow<ProtocolUiState> = _uiState.asStateFlow()

    fun loadHandover(handoverId: String) {
        if (handoverId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.getHandover(handoverId) }
                .onSuccess { handover ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            handover = handover,
                            errorMessage = null
                        )
                    }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "No se pudo cargar el traspaso"
                        )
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

    fun saveMeetingPoint(
        handoverId: String,
        name: String,
        lat: Double,
        lng: Double,
        scheduledAt: String?
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                repository.updateMeetingPoint(handoverId, name, lat, lng, scheduledAt)
                repository.getHandover(handoverId)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        handover = updated,
                        distanceMeters = 0,
                        infoMessage = "Punto de encuentro y cita actualizados."
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "No se pudo actualizar la cita"
                    )
                }
            }
        }
    }

    fun validateGps(
        handoverId: String,
        latitude: Double,
        longitude: Double,
        onSuccess: () -> Unit
    ) {
        updateLocalDistance(latitude, longitude)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.validateGps(handoverId, latitude, longitude) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            infoMessage = "Ubicación verificada correctamente."
                        )
                    }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "No se pudo validar el GPS"
                        )
                    }
                }
        }
    }

    fun confirmInspection(handoverId: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.confirmInspection(handoverId, passed = true) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "No se pudo registrar la inspección"
                        )
                    }
                }
        }
    }

    fun submitEvidencePhotos(
        handoverId: String,
        photoBytes: List<ByteArray>,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.submitEvidencePhotos(handoverId, photoBytes) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "No se pudieron subir las fotografías"
                        )
                    }
                }
        }
    }

    fun submitVoiceSignature(
        handoverId: String,
        audioBytes: ByteArray,
        durationSeconds: Double,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.submitVoiceSignature(handoverId, audioBytes, durationSeconds) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "No se pudo registrar la firma de voz"
                        )
                    }
                }
        }
    }

    fun freezeHandover(handoverId: String, reason: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.freezeHandover(handoverId, reason) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = e.message ?: "No se pudo congelar el traspaso"
                        )
                    }
                }
        }
    }

    fun loadCertificateData(handoverId: String) {
        if (handoverId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val handover = runCatching { repository.getHandover(handoverId) }.getOrNull()
            val cert = runCatching { repository.getCertificate(handoverId) }.getOrNull()
            _uiState.update {
                it.copy(
                    isLoading = false,
                    handover = handover,
                    certificate = cert
                )
            }
        }
    }

    fun submitReview(
        handoverId: String,
        rating: Int,
        comment: String?,
        onCompleted: () -> Unit
    ) {
        if (handoverId.isBlank()) {
            onCompleted()
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.submitReview(handoverId, rating, comment) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onCompleted()
                }
                .onFailure {
                    // Si ya existía una reseña previa (409), permite volver al inicio sin bloquear
                    _uiState.update { it.copy(isSubmitting = false) }
                    onCompleted()
                }
        }
    }
}