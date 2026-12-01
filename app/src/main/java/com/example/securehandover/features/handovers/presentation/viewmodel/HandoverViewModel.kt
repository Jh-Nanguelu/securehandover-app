package com.example.securehandover.features.handovers.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.handovers.data.HandoverDto
import com.example.securehandover.features.handovers.data.HandoverRemoteDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class HandoverViewModel @Inject constructor(
    private val remoteDataSource: HandoverRemoteDataSource
) : ViewModel() {
    private val _handovers = MutableStateFlow<List<HandoverDto>>(emptyList())
    val handovers = _handovers.asStateFlow()
    private val _selected = MutableStateFlow<HandoverDto?>(null)
    val selected = _selected.asStateFlow()
    private val _isLoading = MutableStateFlow(false)
    val isLoading = _isLoading.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun loadHandovers() {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.list() }
                .onSuccess { _handovers.value = it }
                .onFailure { _error.value = it.message ?: "No se pudieron cargar tus traspasos" }
            _isLoading.value = false
        }
    }

    fun loadById(id: String) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.getById(id) }
                .onSuccess { _selected.value = it }
                .onFailure { _error.value = it.message ?: "No se pudo cargar el traspaso" }
            _isLoading.value = false
        }
    }

    fun validateGps(id: String, latitude: Double, longitude: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.stepGps(id, latitude, longitude) }
                .onSuccess { _isLoading.value = false; onSuccess() }
                .onFailure { _error.value = it.message ?: "No se pudo validar el GPS"; _isLoading.value = false }
        }
    }

    fun confirmInspection(id: String, passed: Boolean, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.stepInspection(id, passed) }
                .onSuccess { _isLoading.value = false; onSuccess() }
                .onFailure { _error.value = it.message ?: "No se pudo registrar la inspección"; _isLoading.value = false }
        }
    }

    fun registerEvidence(id: String, photoBytes: List<ByteArray>, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching {
                val paths = photoBytes.map { remoteDataSource.uploadEvidencePhoto(id, it) }
                remoteDataSource.stepEvidence(id, paths)
            }.onSuccess { _isLoading.value = false; onSuccess() }
                .onFailure { _error.value = it.message ?: "No se pudo subir la evidencia"; _isLoading.value = false }
        }
    }

    fun freeze(id: String, reason: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.freeze(id, reason) }
                .onSuccess { _isLoading.value = false; onSuccess() }
                .onFailure { _error.value = it.message ?: "No se pudo congelar el traspaso"; _isLoading.value = false }
        }
    }

    fun completeWithVoice(id: String, audioBytes: ByteArray, durationSeconds: Double, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.completeWithVoice(id, audioBytes, durationSeconds) }
                .onSuccess { _isLoading.value = false; onSuccess() }
                .onFailure { _error.value = it.message ?: "No se pudo completar el traspaso"; _isLoading.value = false }
        }
    }

    fun submitReview(id: String, rating: Int, comment: String?, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _isLoading.value = true; _error.value = null
            runCatching { remoteDataSource.submitReview(id, rating, comment) }
                .onSuccess { _isLoading.value = false; onSuccess() }
                .onFailure { _error.value = it.message ?: "No se pudo enviar la reseña"; _isLoading.value = false }
        }
    }
}
