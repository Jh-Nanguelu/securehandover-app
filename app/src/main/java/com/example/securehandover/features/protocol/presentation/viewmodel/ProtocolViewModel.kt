package com.example.securehandover.features.protocol.presentation.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.location.Location
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import com.example.securehandover.features.protocol.presentation.state.ProtocolUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class ProtocolViewModel @Inject constructor(
    private val repository: ProtocolRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_ACTIVE_SLOT = "step3_active_slot"
        private const val KEY_SLOT_0_PATH = "step3_slot_0_path"
        private const val KEY_SLOT_1_PATH = "step3_slot_1_path"
    }

    private val _uiState = MutableStateFlow(
        ProtocolUiState(step3ActiveSlot = savedStateHandle[KEY_ACTIVE_SLOT] ?: 0)
    )
    val uiState: StateFlow<ProtocolUiState> = _uiState.asStateFlow()

    init {
        restoreSavedStep3Photos()
    }

    private fun restoreSavedStep3Photos() {
        viewModelScope.launch(Dispatchers.IO) {
            val restored = mutableMapOf<Int, ByteArray>()
            listOf(0 to KEY_SLOT_0_PATH, 1 to KEY_SLOT_1_PATH).forEach { (slot, key) ->
                val path: String? = savedStateHandle[key]
                if (!path.isNullOrBlank()) {
                    val file = File(path)
                    if (file.exists() && file.length() > 0L) {
                        restored[slot] = file.readBytes()
                    }
                }
            }
            if (restored.isNotEmpty()) {
                _uiState.update { it.copy(step3Photos = restored) }
            }
        }
    }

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
        onBothArrived: () -> Unit
    ) {
        updateLocalDistance(latitude, longitude)
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                val bothArrived = repository.validateGps(handoverId, latitude, longitude)
                val refreshed = repository.getHandover(handoverId)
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
                if (ready) {
                    onBothArrived()
                }
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "No se pudo validar el GPS"
                    )
                }
            }
        }
    }

    fun verifyQrCode(handoverId: String, qrCode: String, onSuccess: () -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                repository.verifyQrCode(handoverId, qrCode)
                repository.getHandover(handoverId)
            }.onSuccess { updated ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        handover = updated
                    )
                }
                onSuccess()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(
                        isSubmitting = false,
                        errorMessage = e.message ?: "El código QR no coincide"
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

    fun prepareStep3CaptureUri(context: Context, handoverId: String, slot: Int): Uri {
        savedStateHandle[KEY_ACTIVE_SLOT] = slot
        _uiState.update { it.copy(step3ActiveSlot = slot, step3CameraError = null) }

        val rawFile = File(context.cacheDir, "raw_${handoverId}_slot_$slot.jpg")
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            rawFile
        )
    }

    fun onStep3FullPhotoCaptured(context: Context, handoverId: String, success: Boolean) {
        if (!success) return
        val slot = savedStateHandle[KEY_ACTIVE_SLOT] ?: _uiState.value.step3ActiveSlot

        viewModelScope.launch(Dispatchers.IO) {
            val rawFile = File(context.cacheDir, "raw_${handoverId}_slot_$slot.jpg")
            if (!rawFile.exists() || rawFile.length() == 0L) return@launch

            val processedBytes = normalizeAndCompressImage(rawFile) ?: return@launch
            val finalFile = File(context.cacheDir, "final_${handoverId}_slot_$slot.jpg").apply {
                writeBytes(processedBytes)
            }

            val pathKey = if (slot == 0) KEY_SLOT_0_PATH else KEY_SLOT_1_PATH
            savedStateHandle[pathKey] = finalFile.absolutePath

            _uiState.update { state ->
                state.copy(
                    step3Photos = state.step3Photos + (slot to processedBytes),
                    step3CameraError = null,
                    errorMessage = null
                )
            }
        }
    }

    private fun normalizeAndCompressImage(file: File): ByteArray? = runCatching {
        val exif = ExifInterface(file.absolutePath)
        val orientation = exif.getAttributeInt(
            ExifInterface.TAG_ORIENTATION,
            ExifInterface.ORIENTATION_NORMAL
        )

        val rotationDegrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)

        var sampleSize = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / sampleSize > 1600) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, decodeOpts) ?: return null

        val orientedBitmap = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it != decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        ByteArrayOutputStream().use { out ->
            orientedBitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
            orientedBitmap.recycle()
            out.toByteArray()
        }
    }.getOrNull()

    fun setStep3CameraError(message: String?) {
        _uiState.update { it.copy(step3CameraError = message) }
    }

    fun uploadStep3MandatoryPhotos(handoverId: String, onSuccess: () -> Unit) {
        val photos = _uiState.value.step3Photos
        val photo0 = photos[0]
        val photo1 = photos[1]
        if (photo0 == null || photo1 == null) {
            _uiState.update {
                it.copy(errorMessage = "Debes tomar las 2 fotografías obligatorias antes de continuar.")
            }
            return
        }
        submitEvidencePhotos(handoverId, listOf(photo0, photo1), onSuccess)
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
                    _uiState.update { it.copy(isSubmitting = false) }
                    onCompleted()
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

    fun setShowFreezeDialog(visible: Boolean) {
        _uiState.update { it.copy(showFreezeDialog = visible) }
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
        confirmInspection(handoverId) {
            _uiState.update { it.copy(sellerAuthorizedLocally = true, biometricMessage = null) }
            loadHandover(handoverId)
        }
    }

    fun submitManualPin(handoverId: String, onSuccess: () -> Unit) {
        val pin = _uiState.value.manualPinInput
        if (pin.length != 6) return
        verifyQrCode(handoverId, pin, onSuccess)
    }
}