package com.example.securehandover.features.identity.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.identity.data.IdentityRemoteDataSource
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class IdentityViewModel @Inject constructor(
    private val remoteDataSource: IdentityRemoteDataSource
) : ViewModel() {
    private val _frontImage = MutableStateFlow<ByteArray?>(null)
    val frontImage = _frontImage.asStateFlow()
    private val _backImage = MutableStateFlow<ByteArray?>(null)
    val backImage = _backImage.asStateFlow()
    private val _selfieImage = MutableStateFlow<ByteArray?>(null)
    val selfieImage = _selfieImage.asStateFlow()
    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting = _isSubmitting.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _submitted = MutableStateFlow(false)
    val submitted = _submitted.asStateFlow()

    fun setFront(bytes: ByteArray) { _frontImage.value = bytes }
    fun setBack(bytes: ByteArray) { _backImage.value = bytes }
    fun setSelfie(bytes: ByteArray) { _selfieImage.value = bytes }

    fun submit(curp: String? = null) {
        val front = _frontImage.value
        val back = _backImage.value
        val selfie = _selfieImage.value
        if (front == null || back == null || selfie == null) {
            _error.value = "Captura ambos lados de la INE y la selfie en vivo."
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            _error.value = null
            runCatching { remoteDataSource.submit(front, back, selfie, curp) }
                .onSuccess { _submitted.value = true }
                .onFailure { _error.value = it.message ?: "No se pudo enviar la verificación" }
            _isSubmitting.value = false
        }
    }
}
