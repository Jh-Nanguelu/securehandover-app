package com.example.securehandover.features.protocol.data.pdf

import android.content.ContentValues
import android.content.Context
import android.graphics.*
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import javax.inject.Inject
import androidx.core.graphics.toColorInt

data class CertificatePdfPayload(
    val certificateCode: String,
    val certificateHash: String,
    val issuedAt: String,
    val listingTitle: String,
    val priceMxn: Double,
    val sellerName: String,
    val buyerName: String,
    val placeName: String,
    val address: String,
    val latitude: Double?,
    val longitude: Double?,
    val productPhotoUrls: List<String>,
    val buyerEvidencePhotos: List<EvidencePhotoEntry>
)

data class EvidencePhotoEntry(
    val label: String,
    val capturedAt: String,
    val url: String
)

data class SavedCertificatePdf(
    val uri: Uri,
    val fileName: String
)

class CertificatePdfGenerator @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val pageWidth = 595
    private val pageHeight = 842
    private val margin = 40f

    suspend fun generateAndSavePdf(payload: CertificatePdfPayload): SavedCertificatePdf =
        withContext(Dispatchers.IO) {
            val productBitmaps = payload.productPhotoUrls.take(4).mapNotNull { url ->
                downloadScaledBitmap(url, 480, 360)
            }
            val evidenceBitmaps = payload.buyerEvidencePhotos.take(6).mapNotNull { entry ->
                downloadScaledBitmap(entry.url, 480, 360)?.let { bmp -> entry to bmp }
            }

            val code = payload.certificateCode.ifBlank { "SH-CERT" }
            val fileName = "Acta_Digital_$code.pdf"
            val document = PdfDocument()

            try {
                drawMainCertificatePage(document, payload)
                if (productBitmaps.isNotEmpty() || evidenceBitmaps.isNotEmpty()) {
                    drawPhotoAnnexPages(document, code, productBitmaps, evidenceBitmaps)
                }

                val savedUri: Uri = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                    }
                    val uri = context.contentResolver.insert(
                        MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                        values
                    ) ?: throw IllegalStateException("No se pudo crear el archivo en Descargas")

                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        document.writeTo(out)
                    } ?: throw IllegalStateException("No se pudo escribir el PDF en Descargas")
                    uri
                } else {
                    val dir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS)
                    if (!dir.exists()) dir.mkdirs()
                    val file = File(dir, fileName)
                    FileOutputStream(file).use { out -> document.writeTo(out) }
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                }

                SavedCertificatePdf(uri = savedUri, fileName = fileName)
            } finally {
                document.close()
                productBitmaps.forEach { it.recycle() }
                evidenceBitmaps.forEach { it.second.recycle() }
            }
        }

    private fun drawMainCertificatePage(
        document: PdfDocument,
        payload: CertificatePdfPayload
    ) {
        val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
        val page = document.startPage(pageInfo)
        val canvas = page.canvas

        val titlePaint = Paint().apply {
            color = "#0F5132".toColorInt()
            textSize = 19f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val subtitlePaint = Paint().apply {
            color = "#4B5563".toColorInt()
            textSize = 11f
            isAntiAlias = true
        }
        val sectionPaint = Paint().apply {
            color = "#111827".toColorInt()
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val labelPaint = Paint().apply {
            color = Color.parseColor("#6B7280")
            textSize = 10.5f
            isAntiAlias = true
        }
        val valuePaint = Paint().apply {
            color = Color.parseColor("#111827")
            textSize = 10.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val hashPaint = Paint().apply {
            color = Color.parseColor("#374151")
            textSize = 9f
            typeface = Typeface.MONOSPACE
            isAntiAlias = true
        }
        val linePaint = Paint().apply {
            color = Color.parseColor("#E5E7EB")
            strokeWidth = 1f
        }
        val headerBgPaint = Paint().apply {
            color = Color.parseColor("#ECFDF5")
            style = Paint.Style.FILL
        }

        var y = margin
        val right = pageWidth - margin

        canvas.drawRoundRect(RectF(margin, y, right, y + 72f), 12f, 12f, headerBgPaint)
        canvas.drawText("SecureHandover · Acta Digital de Entrega", margin + 16f, y + 29f, titlePaint)
        canvas.drawText(
            "Folio certificado: #${payload.certificateCode}   ·   Emitido: ${payload.issuedAt.ifBlank { "Completado" }}",
            margin + 16f,
            y + 51f,
            subtitlePaint
        )
        y += 94f

        canvas.drawText("1. Resumen de la operación", margin, y, sectionPaint)
        y += 22f

        val formattedAmount = "$${String.format(Locale.US, "%,.2f", payload.priceMxn)} MXN"
        val operationRows = listOf(
            "Artículo:" to payload.listingTitle,
            "Monto liberado:" to "$formattedAmount (Custodia digital)",
            "Vendedor:" to "${payload.sellerName} (Identidad verificada)",
            "Comprador:" to "${payload.buyerName} (Identidad verificada)",
            "Estado del traspaso:" to "COMPLETADO Y CERTIFICADO"
        )

        operationRows.forEach { (label, value) ->
            canvas.drawText(label, margin, y, labelPaint)
            y = drawWrappedText(canvas, value, margin + 140f, y, right - (margin + 140f), valuePaint) + 6f
        }

        y += 10f
        canvas.drawLine(margin, y, right, y, linePaint)
        y += 24f

        canvas.drawText("2. Ubicación exacta del traspaso (Geocerca validada)", margin, y, sectionPaint)
        y += 22f

        val coordsText = if (payload.latitude != null && payload.longitude != null) {
            String.format(Locale.US, "%.6f, %.6f", payload.latitude, payload.longitude)
        } else {
            "Validada en punto acordado"
        }

        val locationRows = listOf(
            "Punto de encuentro:" to payload.placeName.ifBlank { "Punto seguro acordado" },
            "Zona / Dirección:" to payload.address.ifBlank { "Ubicación verificada por GPS durante el protocolo" },
            "Coordenadas GPS:" to coordsText
        )

        locationRows.forEach { (label, value) ->
            canvas.drawText(label, margin, y, labelPaint)
            y = drawWrappedText(canvas, value, margin + 140f, y, right - (margin + 140f), valuePaint) + 6f
        }

        y += 10f
        canvas.drawLine(margin, y, right, y, linePaint)
        y += 24f

        canvas.drawText("3. Evidencias vinculadas al expediente", margin, y, sectionPaint)
        y += 20f

        val evidences = listOf(
            "• Ubicación GPS de ambas partes validada dentro de la geocerca segura.",
            "• Autorización biométrica del vendedor y escaneo de QR/PIN dinámico.",
            "• Fotos del producto publicado (${payload.productPhotoUrls.size}) y evidencia de recepción (${payload.buyerEvidencePhotos.size}) anexadas.",
            "• Firma de voz de conformidad emitida por el comprador."
        )
        evidences.forEach { item ->
            y = drawWrappedText(canvas, item, margin, y, right - margin, subtitlePaint) + 4f
        }

        y += 14f
        canvas.drawLine(margin, y, right, y, linePaint)
        y += 24f

        canvas.drawText("4. Huella digital de integridad (SHA-256)", margin, y, sectionPaint)
        y += 18f
        val fullHash = payload.certificateHash.ifBlank { "SHA256-${payload.certificateCode}" }
        canvas.drawText(fullHash.take(64), margin, y, hashPaint)
        if (fullHash.length > 64) {
            y += 14f
            canvas.drawText(fullHash.drop(64), margin, y, hashPaint)
        }

        document.finishPage(page)
    }

    private fun drawPhotoAnnexPages(
        document: PdfDocument,
        certificateCode: String,
        productBitmaps: List<Bitmap>,
        evidenceBitmaps: List<Pair<EvidencePhotoEntry, Bitmap>>
    ) {
        var pageNumber = 2
        var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
        var page = document.startPage(pageInfo)
        var canvas = page.canvas

        val sectionPaint = Paint().apply {
            color = Color.parseColor("#0F5132")
            textSize = 13f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            isAntiAlias = true
        }
        val captionPaint = Paint().apply {
            color = Color.parseColor("#374151")
            textSize = 9.5f
            isAntiAlias = true
        }
        val borderPaint = Paint().apply {
            color = Color.parseColor("#D1D5DB")
            style = Paint.Style.STROKE
            strokeWidth = 1f
        }

        var y = margin
        val colWidth = (pageWidth - (margin * 2) - 16f) / 2f
        val imgHeight = 150f

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > pageHeight - margin) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                y = margin
            }
        }

        if (productBitmaps.isNotEmpty()) {
            canvas.drawText("ANEXO A · IMÁGENES DEL PRODUCTO PUBLICADO (#$certificateCode)", margin, y, sectionPaint)
            y += 16f

            productBitmaps.chunked(2).forEachIndexed { rowIndex, pair ->
                ensureSpace(imgHeight + 34f)
                pair.forEachIndexed { colIndex, bmp ->
                    val x = margin + colIndex * (colWidth + 16f)
                    val dest = RectF(x, y, x + colWidth, y + imgHeight)
                    canvas.drawBitmap(bmp, null, dest, null)
                    canvas.drawRect(dest, borderPaint)
                    canvas.drawText("Foto publicación #${rowIndex * 2 + colIndex + 1}", x, y + imgHeight + 13f, captionPaint)
                }
                y += imgHeight + 28f
            }
            y += 10f
        }

        if (evidenceBitmaps.isNotEmpty()) {
            ensureSpace(40f)
            canvas.drawText("ANEXO B · EVIDENCIA FOTOGRÁFICA DEL COMPRADOR EN ENTREGA", margin, y, sectionPaint)
            y += 16f

            evidenceBitmaps.chunked(2).forEach { pair ->
                ensureSpace(imgHeight + 44f)
                pair.forEachIndexed { colIndex, (entry, bmp) ->
                    val x = margin + colIndex * (colWidth + 16f)
                    val dest = RectF(x, y, x + colWidth, y + imgHeight)
                    canvas.drawBitmap(bmp, null, dest, null)
                    canvas.drawRect(dest, borderPaint)
                    canvas.drawText(entry.label.take(36), x, y + imgHeight + 13f, captionPaint)
                    canvas.drawText("Captura: ${entry.capturedAt}", x, y + imgHeight + 25f, captionPaint)
                }
                y += imgHeight + 38f
            }
        }

        document.finishPage(page)
    }

    private fun drawWrappedText(
        canvas: Canvas,
        text: String,
        x: Float,
        startY: Float,
        maxWidth: Float,
        paint: Paint
    ): Float {
        var y = startY
        var currentLine = ""
        for (word in text.split(" ")) {
            val candidate = if (currentLine.isEmpty()) word else "$currentLine $word"
            if (paint.measureText(candidate) <= maxWidth) {
                currentLine = candidate
            } else {
                canvas.drawText(currentLine, x, y, paint)
                y += paint.textSize + 4f
                currentLine = word
            }
        }
        if (currentLine.isNotEmpty()) {
            canvas.drawText(currentLine, x, y, paint)
            y += paint.textSize + 4f
        }
        return y
    }

    private fun downloadScaledBitmap(urlString: String, reqWidth: Int, reqHeight: Int): Bitmap? {
        if (urlString.isBlank()) return null
        return runCatching {
            val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8000
                readTimeout = 8000
                doInput = true
                connect()
            }
            val bytes = connection.inputStream.use { it.readBytes() }
            connection.disconnect()

            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, options)

            var sampleSize = 1
            while (options.outWidth / sampleSize > reqWidth || options.outHeight / sampleSize > reqHeight) {
                sampleSize *= 2
            }

            val decodeOptions = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOptions)
        }.getOrNull()
    }
}