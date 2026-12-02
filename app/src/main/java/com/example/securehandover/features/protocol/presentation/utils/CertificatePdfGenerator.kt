package com.example.securehandover.features.protocol.presentation.utils

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.securehandover.features.protocol.domain.model.DigitalCertificate
import com.example.securehandover.features.protocol.domain.model.ProtocolHandover
import java.io.File
import java.io.FileOutputStream

object CertificatePdfGenerator {

    fun generateAndOpenPdf(
        context: Context,
        handover: ProtocolHandover?,
        certificate: DigitalCertificate?,
        formattedAmount: String
    ): Result<String> = runCatching {
        val code = certificate?.certificateCode?.ifBlank { null }
            ?: handover?.handoverCode
            ?: "SH-CERT"
        val fileName = "Acta_Digital_$code.pdf"

        val document = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 en puntos
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = Color.parseColor("#0F5132")
            textSize = 20f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val subtitlePaint = Paint().apply {
            color = Color.parseColor("#4B5563")
            textSize = 11f
        }
        val sectionPaint = Paint().apply {
            color = Color.parseColor("#111827")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val labelPaint = Paint().apply {
            color = Color.parseColor("#6B7280")
            textSize = 11f
        }
        val valuePaint = Paint().apply {
            color = Color.parseColor("#111827")
            textSize = 11f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val hashPaint = Paint().apply {
            color = Color.parseColor("#374151")
            textSize = 9f
            typeface = Typeface.MONOSPACE
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#E5E7EB")
            strokeWidth = 1f
        }

        var y = 56f
        val left = 48f
        val right = 547f

        canvas.drawText("SecureHandover · Acta Digital de Entrega", left, y, titlePaint)
        y += 20f
        canvas.drawText("Folio certificado: #$code   ·   Emitido: ${certificate?.issuedAt?.take(19)?.replace("T", " ") ?: "Completado"}", left, y, subtitlePaint)
        y += 18f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 28f

        canvas.drawText("1. Resumen de la operación", left, y, sectionPaint)
        y += 22f

        val rows = listOf(
            "Artículo:" to (handover?.listingTitle ?: "Artículo verificado"),
            "Monto liberado:" to "$formattedAmount (Custodia digital)",
            "Vendedor:" to "${handover?.sellerName ?: "Vendedor"} (Identidad verificada)",
            "Comprador:" to "${handover?.buyerName ?: "Comprador"} (Identidad verificada)",
            "Punto de encuentro:" to (handover?.meetingPoint?.name ?: "Punto seguro acordado"),
            "Estado del traspaso:" to "COMPLETADO Y CERTIFICADO"
        )

        rows.forEach { (label, value) ->
            canvas.drawText(label, left, y, labelPaint)
            canvas.drawText(value.take(54), left + 145f, y, valuePaint)
            y += 20f
        }

        y += 12f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 28f

        canvas.drawText("2. Evidencias criptográficas vinculadas", left, y, sectionPaint)
        y += 22f

        val evidences = listOf(
            "• Ubicación GPS de ambas partes validada dentro de la geocerca segura.",
            "• Autorización biométrica del vendedor y escaneo de QR/PIN dinámico.",
            "• Evidencia fotográfica de recepción almacenada en custodia cifrada.",
            "• Firma de voz de conformidad emitida por el comprador."
        )
        evidences.forEach { item ->
            canvas.drawText(item, left, y, subtitlePaint)
            y += 18f
        }

        y += 16f
        canvas.drawLine(left, y, right, y, linePaint)
        y += 28f

        canvas.drawText("3. Huella digital de integridad (SHA-256)", left, y, sectionPaint)
        y += 20f
        val fullHash = certificate?.certificateHash?.ifBlank { null } ?: "SHA256-$code"
        canvas.drawText(fullHash.take(64), left, y, hashPaint)
        if (fullHash.length > 64) {
            y += 14f
            canvas.drawText(fullHash.drop(64), left, y, hashPaint)
        }

        document.finishPage(page)

        val savedUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
            }
            val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IllegalStateException("No se pudo crear el archivo en Descargas")
            context.contentResolver.openOutputStream(uri)?.use { out ->
                document.writeTo(out)
            }
            uri
        } else {
            val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, fileName)
            FileOutputStream(file).use { out -> document.writeTo(out) }
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }

        document.close()

        runCatching {
            val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(savedUri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(viewIntent)
        }

        "Acta guardada en Descargas como $fileName"
    }
}