package com.example.securehandover.features.offer.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.offer.domain.model.OfferListingSummary
import kotlin.math.roundToInt

@Composable
fun OfferAmountCard(
    amountInput: String,
    listing: OfferListingSummary?,
    enabled: Boolean,
    formatMxn: (Double) -> String,
    onAmountChanged: (String) -> Unit
) {
    val focusRequester = remember { FocusRequester() }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled) { focusRequester.requestFocus() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.5.dp, ActionGreen.copy(alpha = 0.55f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tu oferta (toca para editar el monto)",
                fontSize = 12.sp,
                color = SecondaryText
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryText
                    )
                    BasicTextField(
                        value = amountInput,
                        onValueChange = onAmountChanged,
                        enabled = enabled,
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = LocalTextStyle.current.copy(
                            fontSize = 32.sp,
                            fontWeight = FontWeight.Bold,
                            color = PrimaryText
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(focusRequester),
                        decorationBox = { innerTextField ->
                            if (amountInput.isEmpty()) {
                                Text(
                                    text = "0",
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = SecondaryText.copy(alpha = 0.4f)
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                Text(
                    text = "MXN",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = SecondaryText
                )
            }

            if (listing != null && enabled && listing.priceMxn > 0.0) {
                val quickOptions = remember(listing.priceMxn) {
                    listOf(
                        "Precio publicado" to listing.priceMxn.roundToInt(),
                        "-5 %" to (listing.priceMxn * 0.95).roundToInt(),
                        "-10 %" to (listing.priceMxn * 0.90).roundToInt()
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    quickOptions.forEach { (label, suggestedAmount) ->
                        val isCurrent = amountInput == suggestedAmount.toString()
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isCurrent) ExitColor else Resume)
                                .border(
                                    BorderStroke(1.dp, if (isCurrent) ActionGreen else BorderColor),
                                    RoundedCornerShape(8.dp)
                                )
                                .clickable { onAmountChanged(suggestedAmount.toString()) }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = label,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isCurrent) ActionGreen else PrimaryText
                            )
                        }
                    }
                }
            }

            Text(
                text = listing?.let {
                    "Precio publicado: ${formatMxn(it.priceMxn)} · Vendedor: ${it.sellerName}"
                } ?: "Obteniendo datos del vendedor...",
                fontSize = 12.sp,
                color = SecondaryText
            )
        }
    }
}