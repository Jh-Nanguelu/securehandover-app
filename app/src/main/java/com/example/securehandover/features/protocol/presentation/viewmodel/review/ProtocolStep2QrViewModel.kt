package com.example.securehandover.features.protocol.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import com.example.securehandover.features.protocol.presentation.state.Step2QrUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class ProtocolStep2QrViewModel @Inject constructor(
    private val repository: ProtocolRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(Step2QrUiState())
    val uiState: StateFlow<Step2QrUiState> = _uiState.asStateFlow()

    fun loadHandover(handoverId: String) {
        if (handoverId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.getHandover(handoverId) }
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

    fun onManualPinChanged(input: String) {
        val sanitized = input.filter { it.isDigit() }.take(6)
        _uiState.update { it.copy(manualPinInput = sanitized, biometricMessage = null) }
    }

    fun setShowQrScanner(visible: Boolean) {
        _uiState.update { it.copy(showQrScanner = visible, biometricMessage = null) }
    }

    fun setBiometricMessage(message: String?) {
        _uiState.update { it.copy(biometricMessage = message) }
    }

    fun getDeterministicPin(handoverId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(handoverId.toByteArray())
            .joinToString("") { "%02x".format(it) }
        val digits = (digest.filter { it.isDigit() } + "641982").take(6)
        return "${digits.take(3)} ${digits.takeLast(3)}"
    }

    fun getQrPayload(handoverId: String): String {
        val rawSix = getDeterministicPin(handoverId).replace(" ", "")
        val code = _uiState.value.handover?.handoverCode ?: "SH"
        return "SH|$handoverId|$code|$rawSix"
    }

    fun onSellerBiometricSuccess(handoverId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.confirmInspection(handoverId, passed = true) }
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isSubmitting = false,
                            sellerAuthorizedLocally = true,
                            biometricMessage = null
                        )
                    }
                    loadHandover(handoverId)
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = e.message ?: "No se pudo autorizar")
                    }
                }
        }
    }

    fun submitManualPin(handoverId: String, onSuccess: () -> Unit) {
        val pin = _uiState.value.manualPinInput
        if (pin.length != 6) return
        verifyQrCode(handoverId, pin, onSuccess)
    }

    fun verifyQrCode(handoverId: String, qrCode: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                repository.verifyQrCode(handoverId, qrCode)
                repository.getHandover(handoverId)
            }.onSuccess { updated ->
                _uiState.update { it.copy(isSubmitting = false, handover = updated) }
                onSuccess()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.message ?: "El código QR no coincide")
                }
            }
        }
    }
}