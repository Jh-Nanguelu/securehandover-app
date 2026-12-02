package com.example.securehandover.features.protocol.presentation.components

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.createBitmap
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.*
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter

private fun buildQrBitmap(content: String, sizePx: Int = 360): Bitmap? = runCatching {
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx)
    createBitmap(sizePx, sizePx).apply {
        for (x in 0 until sizePx) {
            for (y in 0 until sizePx) {
                setPixel(x, y, if (matrix[x, y]) AndroidColor.BLACK else AndroidColor.WHITE)
            }
        }
    }
}.getOrNull()

@Composable
fun SellerBiometricStatusSection(
    isUnlocked: Boolean,
    formattedPin: String,
    qrPayload: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(ExitColor)
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                painter = painterResource(
                    id = if (isUnlocked) R.drawable.ic_shield_check else R.drawable.ic_lock_keyhole
                ),
                contentDescription = null,
                tint = ActionGreen,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = if (isUnlocked) {
                    "Autorización biométrica confirmada · Código activo"
                } else {
                    "Huella pendiente del vendedor"
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = ActionGreen
            )
        }
    }

    if (isUnlocked) {
        val qrBitmap = remember(qrPayload) { buildQrBitmap(qrPayload) }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceColor),
            border = BorderStroke(1.dp, BorderColor),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(ExitColor)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Código de entrega liberado",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ActionGreen
                    )
                }

                if (qrBitmap != null) {
                    Image(
                        bitmap = qrBitmap.asImageBitmap(),
                        contentDescription = "QR de entrega",
                        modifier = Modifier
                            .size(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(12.dp))
                            .padding(6.dp)
                    )
                }

                Text(
                    text = formattedPin,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 4.sp,
                    color = PrimaryText
                )

                Text(
                    text = "Ahora le toca al comprador escanear este QR y registrar las fotos de evidencia.",
                    fontSize = 12.sp,
                    color = SecondaryText,
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@Composable
fun BuyerPinVerificationCard(
    pinValue: String,
    isSubmitting: Boolean,
    onPinChange: (String) -> Unit,
    onValidatePin: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Validación de código del vendedor",
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = PrimaryText
            )

            Text(
                text = "Usa el botón inferior para escanear el QR en la pantalla del vendedor o escribe aquí el código de 6 dígitos:",
                fontSize = 12.sp,
                color = SecondaryText,
                lineHeight = 16.sp
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = pinValue,
                    onValueChange = { input ->
                        onPinChange(input)
                        if (input.filter { it.isDigit() }.length == 6) {
                            focusManager.clearFocus()
                        }
                    },
                    placeholder = {
                        Text(
                            text = "Ej. 641982",
                            fontSize = 13.sp,
                            color = SecondaryText
                        )
                    },
                    textStyle = LocalTextStyle.current.copy(
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 2.sp,
                        color = PrimaryText
                    ),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = {
                            focusManager.clearFocus()
                            if (pinValue.length == 6 && !isSubmitting) {
                                onValidatePin()
                            }
                        }
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = PrimaryText,
                        unfocusedTextColor = PrimaryText,
                        focusedContainerColor = SurfaceColor,
                        unfocusedContainerColor = SurfaceColor,
                        cursorColor = ActionGreen,
                        focusedBorderColor = ActionGreen,
                        unfocusedBorderColor = BorderColor
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f)
                )

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        onValidatePin()
                    },
                    enabled = pinValue.length == 6 && !isSubmitting,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ActionGreen,
                        contentColor = SurfaceColor
                    )
                ) {
                    Text("Validar PIN", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}