package com.example.securehandover.features.protocol.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.data.mapper.toPdfPayload
import com.example.securehandover.features.protocol.data.pdf.CertificatePdfGenerator
import com.example.securehandover.features.protocol.data.pdf.SavedCertificatePdf
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import com.example.securehandover.features.protocol.domain.usecase.FreezeProtocolHandoverUseCase
import com.example.securehandover.features.protocol.domain.usecase.GetProtocolHandoverUseCase
import com.example.securehandover.features.protocol.domain.usecase.SubmitProtocolReviewUseCase
import com.example.securehandover.features.protocol.presentation.state.ProtocolSharedUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProtocolSharedViewModel @Inject constructor(
    private val repository: ProtocolRepository,
    private val pdfGenerator: CertificatePdfGenerator,
    private val getProtocolHandoverUseCase: GetProtocolHandoverUseCase,
    private val freezeProtocolHandoverUseCase: FreezeProtocolHandoverUseCase,
    private val submitProtocolReviewUseCase: SubmitProtocolReviewUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ProtocolSharedUiState())
    val uiState: StateFlow<ProtocolSharedUiState> = _uiState.asStateFlow()

    fun setShowFreezeDialog(visible: Boolean) {
        _uiState.update { it.copy(showFreezeDialog = visible) }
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
                getProtocolHandoverUseCase(handoverId)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        handover = updated,
                        infoMessage = "Punto de encuentro y cita actualizados."
                    )
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.message ?: "No se pudo actualizar la cita")
                }
            }
        }
    }

    fun freezeHandover(handoverId: String, reason: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { freezeProtocolHandoverUseCase(handoverId, reason) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false, showFreezeDialog = false) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = e.message ?: "No se pudo congelar el traspaso")
                    }
                }
        }
    }

    fun loadCertificateData(handoverId: String) {
        if (handoverId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.getCertificate(handoverId) }
                .onSuccess { cert ->
                    _uiState.update { it.copy(isLoading = false, certificate = cert) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "No se pudo cargar el acta digital"
                        )
                    }
                }
        }
    }

    fun exportCertificatePdf(onPdfReady: (SavedCertificatePdf) -> Unit) {
        val certificate = _uiState.value.certificate ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                pdfGenerator.generateAndSavePdf(certificate.toPdfPayload())
            }.onSuccess { savedPdf ->
                _uiState.update { it.copy(isSubmitting = false) }
                onPdfReady(savedPdf)
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "No se pudo generar el PDF del acta"
                    )
                }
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
            runCatching {
                submitProtocolReviewUseCase(handoverId, rating, comment)
            }.onSuccess {
                val cert = runCatching { repository.getCertificate(handoverId) }.getOrNull()
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        certificate = cert ?: it.certificate,
                        infoMessage = "Calificación enviada correctamente."
                    )
                }
                onCompleted()
            }.onFailure { e ->
                val msg = e.message.orEmpty()
                if (msg.contains("Ya registraste", ignoreCase = true)) {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onCompleted()
                } else {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            errorMessage = msg.ifBlank { "No se pudo guardar tu calificación" }
                        )
                    }
                }
            }
        }
    }
}
