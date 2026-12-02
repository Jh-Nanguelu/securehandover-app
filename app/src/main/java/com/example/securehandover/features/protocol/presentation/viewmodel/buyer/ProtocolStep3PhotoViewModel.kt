package com.example.securehandover.features.protocol.presentation.viewmodel.buyer

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import androidx.core.content.FileProvider
import androidx.exifinterface.media.ExifInterface
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import com.example.securehandover.features.protocol.presentation.state.Step3PhotoUiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import javax.inject.Inject

@HiltViewModel
class ProtocolStep3PhotoViewModel @Inject constructor(
    private val repository: ProtocolRepository,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    companion object {
        private const val KEY_ACTIVE_SLOT = "step3_active_slot"
        private const val KEY_SLOT_0_PATH = "step3_slot_0_path"
        private const val KEY_SLOT_1_PATH = "step3_slot_1_path"
    }

    private val _uiState = MutableStateFlow(
        Step3PhotoUiState(activeSlot = savedStateHandle[KEY_ACTIVE_SLOT] ?: 0)
    )
    val uiState: StateFlow<Step3PhotoUiState> = _uiState.asStateFlow()

    init {
        restoreSavedPhotos()
    }

    private fun restoreSavedPhotos() {
        val path0: String? = savedStateHandle[KEY_SLOT_0_PATH]
        val path1: String? = savedStateHandle[KEY_SLOT_1_PATH]
        viewModelScope.launch {
            val restored = withContext(Dispatchers.IO) {
                buildMap {
                    listOf(0 to path0, 1 to path1).forEach { (slot, path) ->
                        if (!path.isNullOrBlank()) {
                            val file = File(path)
                            if (file.exists() && file.length() > 0L) {
                                put(slot, file.readBytes())
                            }
                        }
                    }
                }
            }
            if (restored.isNotEmpty()) {
                _uiState.update { it.copy(photos = restored) }
            }
        }
    }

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

    fun prepareCaptureUri(context: Context, handoverId: String, slot: Int): Uri {
        savedStateHandle[KEY_ACTIVE_SLOT] = slot
        _uiState.update { it.copy(activeSlot = slot, cameraError = null) }

        val rawFile = File(context.cacheDir, "raw_${handoverId}_slot_$slot.jpg")
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", rawFile)
    }

    fun onFullPhotoCaptured(context: Context, handoverId: String, success: Boolean) {
        if (!success) return
        val slot = savedStateHandle[KEY_ACTIVE_SLOT] ?: _uiState.value.activeSlot

        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                val rawFile = File(context.cacheDir, "raw_${handoverId}_slot_$slot.jpg")
                if (!rawFile.exists() || rawFile.length() == 0L) return@withContext null

                val processedBytes = normalizeAndCompressImage(rawFile) ?: return@withContext null
                val finalFile = File(context.cacheDir, "final_${handoverId}_slot_$slot.jpg").apply {
                    writeBytes(processedBytes)
                }
                processedBytes to finalFile.absolutePath
            } ?: return@launch

            val (processedBytes, finalPath) = result
            val pathKey = if (slot == 0) KEY_SLOT_0_PATH else KEY_SLOT_1_PATH
            savedStateHandle[pathKey] = finalPath

            _uiState.update { state ->
                state.copy(
                    photos = state.photos + (slot to processedBytes),
                    cameraError = null,
                    errorMessage = null
                )
            }
        }
    }

    fun setCameraError(message: String?) {
        _uiState.update { it.copy(cameraError = message) }
    }

    fun getDeterministicPin(handoverId: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
            .digest(handoverId.toByteArray())
            .joinToString("") { "%02x".format(it) }
        val digits = (digest.filter { it.isDigit() } + "641982").take(6)
        return "${digits.take(3)} ${digits.takeLast(3)}"
    }

    fun uploadMandatoryPhotos(handoverId: String, onSuccess: () -> Unit) {
        val photo0 = _uiState.value.photos[0]
        val photo1 = _uiState.value.photos[1]
        if (photo0 == null || photo1 == null) {
            _uiState.update {
                it.copy(errorMessage = "Toma las 2 fotografías obligatorias antes de continuar.")
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching { repository.submitEvidencePhotos(handoverId, listOf(photo0, photo1)) }
                .onSuccess {
                    _uiState.update { it.copy(isSubmitting = false) }
                    onSuccess()
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isSubmitting = false, errorMessage = e.message ?: "No se pudieron subir las fotos")
                    }
                }
        }
    }

    private fun normalizeAndCompressImage(file: File): ByteArray? = runCatching {
        val exif = ExifInterface(file.absolutePath)
        val rotationDegrees = when (
            exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)
        ) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)

        var sampleSize = 1
        val maxSide = maxOf(bounds.outWidth, bounds.outHeight)
        while (maxSide / sampleSize > 1600) sampleSize *= 2

        val decoded = BitmapFactory.decodeFile(
            file.absolutePath,
            BitmapFactory.Options().apply { inSampleSize = sampleSize }
        ) ?: return null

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
}