package com.example.securehandover.features.protocol.presentation.viewmodel.mandatory

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Build
import android.os.Bundle
import android.os.ParcelFileDescriptor
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.securehandover.features.protocol.domain.repository.ProtocolRepository
import com.example.securehandover.features.protocol.presentation.state.Step4VoiceUiState
import com.example.securehandover.features.protocol.presentation.state.VoiceChallenge
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.text.Normalizer
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

@HiltViewModel
class ProtocolStep4VoiceViewModel @Inject constructor(
    private val repository: ProtocolRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(Step4VoiceUiState())
    val uiState: StateFlow<Step4VoiceUiState> = _uiState.asStateFlow()

    private var timerJob: Job? = null
    private var captureJob: Job? = null
    private var audioRecord: AudioRecord? = null
    private var pipeWriteStream: ParcelFileDescriptor.AutoCloseOutputStream? = null
    private var pipeReadFd: ParcelFileDescriptor? = null
    private var speechRecognizer: SpeechRecognizer? = null
    private var recordingStartedAt: Long = 0L
    private var confirmedTranscript: String = ""

    private val challengeWords = listOf(
        "LIMA", "NUBE", "ROCA", "SOL", "PINO", "LAGO",
        "FAROL", "NORTE", "BRISA", "PLATA", "MONTE", "TORRE",
        "DELTA", "CORAL", "BOSQUE", "CIMA", "CAMPO", "VALLE"
    )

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

    fun startVoiceSession() {
        regenerateChallenge()
        startCountdown()
    }

    fun regenerateChallenge() {
        val shuffled = challengeWords.shuffled()
        val challenge = VoiceChallenge(
            word1 = shuffled[0],
            num1 = (11..98).random(),
            word2 = shuffled[1],
            num2 = (11..98).random()
        )

        confirmedTranscript = ""
        _uiState.update {
            it.copy(
                challenge = challenge,
                remainingSeconds = 120,
                audioPath = null,
                durationSeconds = 0.0,
                liveTranscript = "",
                isPhraseValid = false,
                validationMessage = null,
                errorMessage = null
            )
        }
    }

    private fun startCountdown() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000L.milliseconds)
                val state = _uiState.value
                if (state.isRecording) continue
                if (state.remainingSeconds > 1) {
                    _uiState.update { it.copy(remainingSeconds = it.remainingSeconds - 1) }
                } else if (!state.hasValidRecording) {
                    regenerateChallenge()
                    _uiState.update {
                        it.copy(validationMessage = "El código anterior expiró. Generamos uno nuevo para ti.")
                    }
                } else {
                    _uiState.update { it.copy(remainingSeconds = 120) }
                }
            }
        }
    }

    fun toggleRecording(context: Context, handoverId: String) {
        if (_uiState.value.isRecording) {
            stopRecordingAndValidate()
        } else {
            startRecording(context, handoverId)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startRecording(context: Context, handoverId: String) {
        if (!SpeechRecognizer.isRecognitionAvailable(context)) {
            _uiState.update {
                it.copy(
                    validationMessage = "El reconocimiento de voz no está disponible en este dispositivo."
                )
            }
            return
        }

        releaseAudioCapture()
        confirmedTranscript = ""
        recordingStartedAt = System.currentTimeMillis()

        val wavFile = File(context.cacheDir, "voice_${handoverId}_${System.currentTimeMillis()}.wav")

        _uiState.update {
            it.copy(
                isRecording = true,
                audioPath = wavFile.absolutePath,
                liveTranscript = "",
                isPhraseValid = false,
                validationMessage = null,
                errorMessage = null
            )
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            startPipedCaptureAndRecognition(context, wavFile)
        } else {
            startDirectSpeechRecognition(context, externalSource = null, onMicConflict = null)
        }
    }

    @SuppressLint("MissingPermission")
    private fun startPipedCaptureAndRecognition(context: Context, wavFile: File) {
        val sampleRate = 16000
        val channelConfig = AudioFormat.CHANNEL_IN_MONO
        val audioFormat = AudioFormat.ENCODING_PCM_16BIT
        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        val bufferSize = (minBuf * 2).coerceAtLeast(4096)

        val recorder = runCatching {
            AudioRecord(
                MediaRecorder.AudioSource.VOICE_RECOGNITION,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )
        }.getOrNull()

        if (recorder == null || recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder?.release()
            startDirectSpeechRecognition(context, externalSource = null, onMicConflict = null)
            return
        }

        val pipe = runCatching { ParcelFileDescriptor.createPipe() }.getOrNull()
        if (pipe == null) {
            recorder.release()
            startDirectSpeechRecognition(context, externalSource = null, onMicConflict = null)
            return
        }

        pipeReadFd = pipe[0]
        val writeOut = ParcelFileDescriptor.AutoCloseOutputStream(pipe[1])
        pipeWriteStream = writeOut
        audioRecord = recorder

        recorder.startRecording()

        captureJob = viewModelScope.launch(Dispatchers.IO) {
            val buffer = ByteArray(bufferSize)
            var totalPcmBytes = 0L
            FileOutputStream(wavFile).use { fileOut ->
                // Reserva 44 bytes para cabecera WAV
                fileOut.write(ByteArray(44))
                while (isActive && _uiState.value.isRecording) {
                    val read = recorder.read(buffer, 0, buffer.size)
                    if (read > 0) {
                        fileOut.write(buffer, 0, read)
                        totalPcmBytes += read
                        runCatching {
                            writeOut.write(buffer, 0, read)
                            writeOut.flush()
                        }
                    }
                }
            }
            writeWavHeader(wavFile, totalPcmBytes, sampleRate, 1, 16)
            runCatching { writeOut.close() }
        }

        startDirectSpeechRecognition(
            context = context,
            externalSource = pipeReadFd,
            onMicConflict = {
                releaseAudioCapture()
                startDirectSpeechRecognition(context, externalSource = null, onMicConflict = null)
            }
        )
    }

    private fun startDirectSpeechRecognition(
        context: Context,
        externalSource: ParcelFileDescriptor?,
        onMicConflict: (() -> Unit)?
    ) {
        val challenge = _uiState.value.challenge
        val biasingWords = arrayListOf(
            challenge.word1,
            challenge.word2,
            challenge.num1.toString(),
            challenge.num2.toString(),
            "conformidad",
            "recibí",
            "conforme"
        )

        runCatching {
            speechRecognizer?.destroy()
            val recognizer = SpeechRecognizer.createSpeechRecognizer(context)
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, "es-MX")
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "es-MX")
                putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, true)
                putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 5)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_COMPLETE_SILENCE_LENGTH_MILLIS, 3500L)
                putExtra(RecognizerIntent.EXTRA_SPEECH_INPUT_POSSIBLY_COMPLETE_SILENCE_LENGTH_MILLIS, 3000L)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    putStringArrayListExtra(RecognizerIntent.EXTRA_BIASING_STRINGS, biasingWords)
                    if (externalSource != null) {
                        putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE, externalSource)
                        putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_CHANNEL_COUNT, 1)
                        putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_ENCODING, AudioFormat.ENCODING_PCM_16BIT)
                        putExtra(RecognizerIntent.EXTRA_AUDIO_SOURCE_SAMPLING_RATE, 16000)
                    }
                }
            }

            recognizer.setRecognitionListener(object : RecognitionListener {
                override fun onReadyForSpeech(params: Bundle?) = Unit
                override fun onBeginningOfSpeech() = Unit
                override fun onRmsChanged(rmsdB: Float) = Unit
                override fun onBufferReceived(buffer: ByteArray?) = Unit
                override fun onEndOfSpeech() = Unit

                override fun onError(error: Int) {
                    if ((error == SpeechRecognizer.ERROR_AUDIO ||
                                error == SpeechRecognizer.ERROR_RECOGNIZER_BUSY) &&
                        onMicConflict != null &&
                        _uiState.value.isRecording
                    ) {
                        onMicConflict()
                        return
                    }

                    if (_uiState.value.isRecording &&
                        externalSource == null &&
                        (error == SpeechRecognizer.ERROR_SPEECH_TIMEOUT ||
                                error == SpeechRecognizer.ERROR_NO_MATCH)
                    ) {
                        runCatching { recognizer.startListening(intent) }
                    }
                }

                override fun onResults(results: Bundle?) {
                    val matches = results
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        .orEmpty()
                    val best = matches.firstOrNull().orEmpty()
                    if (best.isNotBlank()) {
                        confirmedTranscript = "$confirmedTranscript $best".trim()
                        // Guardamos todas las alternativas separadas por | internamente o evaluamos la mejor
                        _uiState.update { it.copy(liveTranscript = confirmedTranscript) }
                    }
                    if (!_uiState.value.isRecording) {
                        evaluateSpokenTranscript(
                            primaryTranscript = confirmedTranscript,
                            alternatives = matches
                        )
                    } else if (externalSource == null) {
                        runCatching { recognizer.startListening(intent) }
                    }
                }

                override fun onPartialResults(partialResults: Bundle?) {
                    val partial = partialResults
                        ?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
                        ?.firstOrNull()
                        .orEmpty()
                    if (partial.isNotBlank()) {
                        val combined = "$confirmedTranscript $partial".trim()
                        _uiState.update { it.copy(liveTranscript = combined) }
                    }
                }

                override fun onEvent(eventType: Int, params: Bundle?) = Unit
            })

            speechRecognizer = recognizer
            recognizer.startListening(intent)
        }.onFailure {
            _uiState.update {
                it.copy(
                    isRecording = false,
                    validationMessage = "No se pudo iniciar el reconocimiento de voz. Intenta de nuevo."
                )
            }
        }
    }

    fun stopRecordingAndValidate() {
        val elapsedSec = ((System.currentTimeMillis() - recordingStartedAt).coerceAtLeast(1000L)) / 1000.0
        _uiState.update { it.copy(isRecording = false, durationSeconds = elapsedSec) }

        releaseAudioCapture()
        runCatching { speechRecognizer?.stopListening() }

        viewModelScope.launch {
            // Espera breve para recibir el resultado final de SpeechRecognizer tras detener el audio
            delay(650L.milliseconds)
            evaluateSpokenTranscript(
                primaryTranscript = _uiState.value.liveTranscript,
                alternatives = emptyList()
            )
        }
    }

    private fun releaseAudioCapture() {
        captureJob?.cancel()
        captureJob = null
        runCatching {
            audioRecord?.stop()
            audioRecord?.release()
        }
        audioRecord = null
        runCatching { pipeWriteStream?.close() }
        pipeWriteStream = null
        runCatching { pipeReadFd?.close() }
        pipeReadFd = null
    }

    private fun evaluateSpokenTranscript(primaryTranscript: String, alternatives: List<String>) {
        val combinedPool = (listOf(primaryTranscript) + alternatives)
            .filter { it.isNotBlank() }
            .joinToString(" ")

        if (combinedPool.isBlank()) {
            _uiState.update {
                it.copy(
                    isPhraseValid = false,
                    validationMessage = "No detectamos palabras. Habla claro cerca del micrófono leyendo la frase y el código."
                )
            }
            return
        }

        val normalized = normalizeSpanishSpeech(combinedPool)
        val phoneticPool = toSpanishPhonetic(normalized)

        val challenge = _uiState.value.challenge
        val w1 = normalizeSpanishSpeech(challenge.word1)
        val w2 = normalizeSpanishSpeech(challenge.word2)
        val n1 = challenge.num1.toString()
        val n2 = challenge.num2.toString()

        val hasWord1 = normalized.contains(w1) || phoneticPool.contains(toSpanishPhonetic(w1))
        val hasWord2 = normalized.contains(w2) || phoneticPool.contains(toSpanishPhonetic(w2))
        val hasNum1 = normalized.contains(n1)
        val hasNum2 = normalized.contains(n2)

        val missing = buildList {
            if (!hasWord1) add(challenge.word1)
            if (!hasNum1) add(challenge.num1.toString())
            if (!hasWord2) add(challenge.word2)
            if (!hasNum2) add(challenge.num2.toString())
        }

        if (missing.isEmpty()) {
            _uiState.update {
                it.copy(
                    isPhraseValid = true,
                    validationMessage = "Código dinámico verificado correctamente.",
                    errorMessage = null
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    isPhraseValid = false,
                    validationMessage = "No coincide con el código dinámico (faltó: ${missing.joinToString(" · ")}). Graba de nuevo leyendo la frase completa."
                )
            }
        }
    }

    private fun toSpanishPhonetic(text: String): String = text
        .replace("v", "b")
        .replace("z", "s")
        .replace("ce", "se")
        .replace("ci", "si")
        .replace("ll", "y")
        .replace("h", "")

    private fun normalizeSpanishSpeech(input: String): String {
        var text = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
            .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
            .replace("[^a-z0-9\\s]".toRegex(), " ")
            .replace("\\s+".toRegex(), " ")
            .trim()

        // Une dígitos separados por espacio (ej. "4 7" -> "47")
        text = text.replace("(\\d)\\s+(\\d)".toRegex(), "$1$2")

        val tens = mapOf(
            "noventa" to 90, "ochenta" to 80, "setenta" to 70, "sesenta" to 60,
            "cincuenta" to 50, "cuarenta" to 40, "treinta" to 30
        )
        val units = mapOf(
            "uno" to 1, "un" to 1, "dos" to 2, "tres" to 3, "cuatro" to 4,
            "cinco" to 5, "seis" to 6, "siete" to 7, "ocho" to 8, "nueve" to 9
        )
        tens.forEach { (tWord, tVal) ->
            units.forEach { (uWord, uVal) ->
                text = text.replace("$tWord y $uWord", "${tVal + uVal}")
            }
            text = text.replace(tWord, "$tVal")
        }
        val twenties = mapOf(
            "veintiuno" to "21", "veintidos" to "22", "veintitres" to "23", "veinticuatro" to "24",
            "veinticinco" to "25", "veintiseis" to "26", "veintisiete" to "27", "veintiocho" to "28",
            "veintinueve" to "29", "veinte" to "20", "diecinueve" to "19", "dieciocho" to "18",
            "diecisiete" to "17", "dieciseis" to "16", "quince" to "15", "catorce" to "14",
            "trece" to "13", "doce" to "12", "once" to "11", "diez" to "10"
        )
        twenties.forEach { (word, num) -> text = text.replace(word, num) }
        return text
    }

    fun submitVoiceSignature(handoverId: String, onSuccess: () -> Unit) {
        val state = _uiState.value
        if (!state.isPhraseValid || state.liveTranscript.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "Debes leer en voz alta el código dinámico antes de confirmar.")
            }
            return
        }

        val file = state.audioPath?.let { File(it) }
        val audioBytes = if (file != null && file.exists() && file.length() > 44L) {
            file.readBytes()
        } else {
            createSilentWavFallback()
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }
            runCatching {
                repository.submitVoiceSignature(
                    handoverId = handoverId,
                    audioBytes = audioBytes,
                    durationSeconds = state.durationSeconds.coerceAtLeast(1.5),
                    dynamicCode = state.challenge.displayCode,
                    spokenTranscript = state.liveTranscript
                )
            }.onSuccess {
                _uiState.update { it.copy(isSubmitting = false) }
                onSuccess()
            }.onFailure { e ->
                _uiState.update {
                    it.copy(isSubmitting = false, errorMessage = e.message ?: "No se pudo guardar la firma de voz")
                }
            }
        }
    }

    private fun writeWavHeader(
        file: File,
        totalAudioLen: Long,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        if (!file.exists() || totalAudioLen <= 0L) return
        val totalDataLen = totalAudioLen + 36
        val byteRate = (sampleRate * channels * bitsPerSample / 8).toLong()
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(totalDataLen.toInt())
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort())
            putShort(channels.toShort())
            putInt(sampleRate)
            putInt(byteRate.toInt())
            putShort((channels * bitsPerSample / 8).toShort())
            putShort(bitsPerSample.toShort())
            put("data".toByteArray())
            putInt(totalAudioLen.toInt())
        }.array()

        runCatching {
            RandomAccessFile(file, "rw").use { raf ->
                raf.seek(0)
                raf.write(header)
            }
        }
    }

    private fun createSilentWavFallback(): ByteArray {
        val out = ByteArrayOutputStream()
        val pcmLen = 16000 * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray())
            putInt(pcmLen + 36)
            put("WAVE".toByteArray())
            put("fmt ".toByteArray())
            putInt(16)
            putShort(1.toShort())
            putShort(1.toShort())
            putInt(16000)
            putInt(32000)
            putShort(2.toShort())
            putShort(16.toShort())
            put("data".toByteArray())
            putInt(pcmLen)
        }.array()
        out.write(header)
        out.write(ByteArray(pcmLen))
        return out.toByteArray()
    }

    override fun onCleared() {
        super.onCleared()
        timerJob?.cancel()
        releaseAudioCapture()
        runCatching { speechRecognizer?.destroy() }
    }
}