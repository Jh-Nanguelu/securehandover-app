package com.example.securehandover.features.handovers.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.handovers.domain.model.Handover
import com.example.securehandover.features.handovers.domain.repository.HandoverRepository
import com.example.securehandover.features.handovers.presentation.state.HandoverTab
import com.example.securehandover.features.handovers.presentation.state.HandoversUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HandoverViewModel @Inject constructor(
    private val repository: HandoverRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HandoversUiState())
    val uiState: StateFlow<HandoversUiState> = _uiState.asStateFlow()

    private val _handovers = MutableStateFlow<List<Handover>>(emptyList())
    val handovers: StateFlow<List<Handover>> = _handovers.asStateFlow()

    private val _selected = MutableStateFlow<Handover?>(null)
    val selected: StateFlow<Handover?> = _selected.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun selectTab(tab: HandoverTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun loadHandovers() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val handoversDeferred = async { runCatching { repository.listHandovers() } }
            val offersDeferred = async { runCatching { repository.listOffers() } }

            val handoversResult = handoversDeferred.await()
            val offersResult = offersDeferred.await()

            val loadedHandovers = handoversResult.getOrElse { emptyList() }
            val loadedOffers = offersResult.getOrElse { emptyList() }
            val err = handoversResult.exceptionOrNull()?.message
                ?: offersResult.exceptionOrNull()?.message

            _handovers.value = loadedHandovers
            _isLoading.value = false
            _error.value = err

            _uiState.update { state ->
                val nextTab = if (loadedHandovers.none {
                        it.status != "completed" && it.status != "disputed_frozen" && it.status != "cancelled"
                    } && loadedOffers.any { it.isPending }
                ) {
                    HandoverTab.OFFERS
                } else {
                    state.selectedTab
                }
                state.copy(
                    isLoading = false,
                    handovers = loadedHandovers,
                    offers = loadedOffers,
                    selectedTab = nextTab,
                    errorMessage = err
                )
            }
        }
    }

    fun acceptOffer(offerId: String, onAccepted: (handoverId: String) -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(processingOfferId = offerId, errorMessage = null) }
            runCatching { repository.acceptOffer(offerId) }
                .onSuccess { handoverId ->
                    _uiState.update { it.copy(processingOfferId = null, selectedTab = HandoverTab.ACTIVE) }
                    loadHandovers()
                    if (handoverId.isNotBlank()) onAccepted(handoverId)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            processingOfferId = null,
                            errorMessage = e.message ?: "No se pudo aceptar la oferta"
                        )
                    }
                }
        }
    }

    fun rejectOffer(offerId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(processingOfferId = offerId, errorMessage = null) }
            runCatching { repository.rejectOffer(offerId) }
                .onSuccess {
                    _uiState.update { it.copy(processingOfferId = null) }
                    loadHandovers()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(
                            processingOfferId = null,
                            errorMessage = e.message ?: "No se pudo rechazar la oferta"
                        )
                    }
                }
        }
    }

    fun loadById(id: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.getHandoverById(id) }
                .onSuccess { _selected.value = it }
                .onFailure { _error.value = it.message ?: "No se pudo cargar el traspaso" }
            _isLoading.value = false
        }
    }

    fun validateGps(id: String, latitude: Double, longitude: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.stepGps(id, latitude, longitude) }
                .onSuccess {
                    _isLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message ?: "No se pudo validar el GPS"
                    _isLoading.value = false
                }
        }
    }

    fun confirmInspection(id: String, passed: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.stepInspection(id, passed) }
                .onSuccess {
                    _isLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message ?: "No se pudo registrar la inspección"
                    _isLoading.value = false
                }
        }
    }

    fun registerEvidence(id: String, photoBytes: List<ByteArray>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.registerEvidence(id, photoBytes) }
                .onSuccess {
                    _isLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message ?: "No se pudo subir la evidencia"
                    _isLoading.value = false
                }
        }
    }

    fun freeze(id: String, reason: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.freeze(id, reason) }
                .onSuccess {
                    _isLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message ?: "No se pudo congelar el traspaso"
                    _isLoading.value = false
                }
        }
    }

    fun completeWithVoice(id: String, audioBytes: ByteArray, durationSeconds: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.completeWithVoice(id, audioBytes, durationSeconds) }
                .onSuccess {
                    _isLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message ?: "No se pudo completar el traspaso"
                    _isLoading.value = false
                }
        }
    }

    fun submitReview(id: String, rating: Int, comment: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            runCatching { repository.submitReview(id, rating, comment) }
                .onSuccess {
                    _isLoading.value = false
                    onSuccess()
                }
                .onFailure {
                    _error.value = it.message ?: "No se pudo enviar la reseña"
                    _isLoading.value = false
                }
        }
    }
}