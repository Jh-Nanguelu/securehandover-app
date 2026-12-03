package com.example.securehandover.features.identity.data.datasource

import android.graphics.Bitmap
import com.example.securehandover.features.identity.domain.model.FrameAnalysisResult
import com.example.securehandover.features.identity.domain.model.IneSide
import com.example.securehandover.features.identity.domain.model.LivenessStep
import com.google.mlkit.vision.barcode.BarcodeScanning
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class NativeBiometricDataSource @Inject constructor() {

    private val textRecognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS)
    private val barcodeScanner = BarcodeScanning.getClient()

    private val ineFaceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .build()
    )

    private val livenessFaceDetector = FaceDetection.getClient(
        FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.28f)
            .build()
    )

    private val curpRegex = Regex("[A-Z]{4}\\d{6}[HM][A-Z]{5}[A-Z0-9]\\d")

    suspend fun analyzeIne(bitmap: Bitmap, side: IneSide, frontBytes: ByteArray?): FrameAnalysisResult {
        val image = InputImage.fromBitmap(bitmap, 0)
        val detectedText = recognizeText(image).uppercase()

        return when (side) {
            IneSide.FRONT -> {
                val hasIneKeywords = listOf(
                    "INSTITUTO NACIONAL ELECTORAL",
                    "CREDENCIAL PARA VOTAR",
                    "CLAVE DE ELECTOR",
                    "CURP",
                    "MÉXICO",
                    "MEXICO"
                ).count { detectedText.contains(it) } >= 2

                if (!hasIneKeywords) {
                    return FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = "Acerca el frente de tu INE dentro del marco"
                    )
                }

                val faces = detectFaces(ineFaceDetector, image)
                if (faces.isEmpty()) {
                    return FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = "Asegúrate de que la foto de tu INE sea visible y sin reflejos"
                    )
                }

                val extractedCurp = curpRegex.find(detectedText.replace(" ", ""))?.value
                FrameAnalysisResult(
                    isValid = true,
                    feedbackMessage = "Frente de INE validado correctamente",
                    extractedCurp = extractedCurp
                )
            }

            IneSide.BACK -> {
                val barcodes = scanBarcodes(image)
                val hasBackMarkers = barcodes.isNotEmpty() ||
                        detectedText.contains("IDMEX") ||
                        detectedText.contains("<<")

                if (!hasBackMarkers) {
                    return FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = "Voltea tu INE y enfoca el código QR / código de barras"
                    )
                }

                if (frontBytes != null && bitmapToJpeg(bitmap).contentEquals(frontBytes)) {
                    return FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = "Captura el reverso, no el frente de la credencial"
                    )
                }

                FrameAnalysisResult(
                    isValid = true,
                    feedbackMessage = "Reverso de INE validado correctamente"
                )
            }
        }
    }

    suspend fun analyzeSelfie(bitmap: Bitmap, currentStep: LivenessStep): FrameAnalysisResult {
        val image = InputImage.fromBitmap(bitmap, 0)
        val faces = detectFaces(livenessFaceDetector, image)

        if (faces.isEmpty()) {
            return FrameAnalysisResult(
                isValid = false,
                feedbackMessage = "No detectamos tu rostro. Ubícate frente a la cámara",
                nextLivenessStep = LivenessStep.ALIGN_FACE
            )
        }

        if (faces.size > 1) {
            return FrameAnalysisResult(
                isValid = false,
                feedbackMessage = "Solo debe aparecer una persona en pantalla",
                nextLivenessStep = LivenessStep.ALIGN_FACE
            )
        }

        val face = faces.first()
        val yaw = face.headEulerAngleY // positivo/negativo según giro horizontal
        val leftEye = face.leftEyeOpenProbability ?: 1f
        val rightEye = face.rightEyeOpenProbability ?: 1f

        return when (currentStep) {
            LivenessStep.ALIGN_FACE -> {
                val isCentered = kotlin.math.abs(yaw) < 12f
                if (isCentered) {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.BLINK_EYES.instruction,
                        nextLivenessStep = LivenessStep.BLINK_EYES
                    )
                } else {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.ALIGN_FACE.instruction,
                        nextLivenessStep = LivenessStep.ALIGN_FACE
                    )
                }
            }

            LivenessStep.BLINK_EYES -> {
                if (leftEye < 0.25f && rightEye < 0.25f) {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.TURN_HEAD.instruction,
                        nextLivenessStep = LivenessStep.TURN_HEAD
                    )
                } else {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.BLINK_EYES.instruction,
                        nextLivenessStep = LivenessStep.BLINK_EYES
                    )
                }
            }

            LivenessStep.TURN_HEAD -> {
                if (kotlin.math.abs(yaw) >= 15f) {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.LOOK_STRAIGHT.instruction,
                        nextLivenessStep = LivenessStep.LOOK_STRAIGHT
                    )
                } else {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.TURN_HEAD.instruction,
                        nextLivenessStep = LivenessStep.TURN_HEAD
                    )
                }
            }

            LivenessStep.LOOK_STRAIGHT, LivenessStep.CAPTURED -> {
                if (kotlin.math.abs(yaw) < 10f && leftEye > 0.6f && rightEye > 0.6f) {
                    FrameAnalysisResult(
                        isValid = true,
                        feedbackMessage = LivenessStep.CAPTURED.instruction,
                        nextLivenessStep = LivenessStep.CAPTURED
                    )
                } else {
                    FrameAnalysisResult(
                        isValid = false,
                        feedbackMessage = LivenessStep.LOOK_STRAIGHT.instruction,
                        nextLivenessStep = LivenessStep.LOOK_STRAIGHT
                    )
                }
            }
        }
    }

    fun bitmapToJpeg(bitmap: Bitmap, quality: Int = 88): ByteArray =
        ByteArrayOutputStream().use { stream ->
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            stream.toByteArray()
        }

    private suspend fun recognizeText(image: InputImage): String =
        suspendCancellableCoroutine { cont ->
            textRecognizer.process(image)
                .addOnSuccessListener { if (cont.isActive) cont.resume(it.text) }
                .addOnFailureListener { if (cont.isActive) cont.resume("") }
        }

    private suspend fun scanBarcodes(image: InputImage) =
        suspendCancellableCoroutine { cont ->
            barcodeScanner.process(image)
                .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
                .addOnFailureListener { if (cont.isActive) cont.resume(emptyList()) }
        }

    private suspend fun detectFaces(
        detector: com.google.mlkit.vision.face.FaceDetector,
        image: InputImage
    ) = suspendCancellableCoroutine { cont ->
        detector.process(image)
            .addOnSuccessListener { if (cont.isActive) cont.resume(it) }
            .addOnFailureListener { if (cont.isActive) cont.resume(emptyList()) }
    }
}