package com.example.securehandover.features.offer.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.*
import com.example.securehandover.features.offer.domain.model.SavedPaymentCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentCardBottomSheet(
    savedCards: List<SavedPaymentCard>,
    selectedCard: SavedPaymentCard?,
    cardFormError: String?,
    onSelectCard: (SavedPaymentCard) -> Unit,
    onAddCard: (number: String, holder: String, expiry: String, isDebit: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var addingNew by remember(savedCards) { mutableStateOf(savedCards.isEmpty()) }
    var cardNumber by remember { mutableStateOf("") }
    var holderName by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvv by remember { mutableStateOf("") }
    var isDebit by remember { mutableStateOf(true) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = PrimaryText,
        unfocusedTextColor = PrimaryText,
        cursorColor = ActionGreen,
        focusedBorderColor = ActionGreen,
        unfocusedBorderColor = BorderColor,
        focusedLabelColor = ActionGreen,
        unfocusedLabelColor = SecondaryText,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White
    )

    val inputTextStyle = TextStyle(
        color = PrimaryText,
        fontSize = 15.sp,
        fontWeight = FontWeight.Medium
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = SurfaceColor
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = if (addingNew) "Agregar tarjeta de débito o crédito" else "Selecciona tu tarjeta",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = PrimaryText
            )

            if (!addingNew && savedCards.isNotEmpty()) {
                savedCards.forEach { card ->
                    val isSelected = card.id == selectedCard?.id
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isSelected) ExitColor else Color.White)
                            .border(
                                BorderStroke(1.5.dp, if (isSelected) ActionGreen else BorderColor),
                                RoundedCornerShape(14.dp)
                            )
                            .clickable { onSelectCard(card) }
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${if (card.isDebit) "Débito" else "Crédito"} ${card.brand.displayName} ••• ${card.last4}",
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = PrimaryText
                                )
                                Text(
                                    text = "${card.holderName} · Vence ${card.expiryMonthYear}",
                                    fontSize = 12.sp,
                                    color = SecondaryText
                                )
                            }
                            if (isSelected) {
                                Text("Activa", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = ActionGreen)
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = { addingNew = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("+ Agregar nueva tarjeta", color = ActionGreen, fontWeight = FontWeight.SemiBold)
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = isDebit,
                        onClick = { isDebit = true },
                        label = {
                            Text(
                                "Débito",
                                color = if (isDebit) Color.White else PrimaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ActionGreen,
                            containerColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = !isDebit,
                        onClick = { isDebit = false },
                        label = {
                            Text(
                                "Crédito",
                                color = if (!isDebit) Color.White else PrimaryText,
                                fontWeight = FontWeight.SemiBold
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = ActionGreen,
                            containerColor = Color.White
                        )
                    )
                }

                OutlinedTextField(
                    value = cardNumber,
                    onValueChange = { input ->
                        cardNumber = input.filter { it.isDigit() }.take(16)
                    },
                    label = { Text("Número de tarjeta (16 dígitos)") },
                    textStyle = inputTextStyle,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = holderName,
                    onValueChange = { holderName = it },
                    label = { Text("Nombre del titular") },
                    textStyle = inputTextStyle,
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = expiry,
                        onValueChange = { input ->
                            val digits = input.filter { it.isDigit() }.take(4)
                            expiry = if (digits.length > 2) "${digits.take(2)}/${digits.drop(2)}" else digits
                        },
                        label = { Text("MM/AA") },
                        textStyle = inputTextStyle,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = cvv,
                        onValueChange = { cvv = it.filter { c -> c.isDigit() }.take(4) },
                        label = { Text("CVV") },
                        textStyle = inputTextStyle,
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (cardFormError != null) {
                    Text(text = cardFormError, color = RiskText, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (savedCards.isNotEmpty()) {
                        OutlinedButton(
                            onClick = { addingNew = false },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Cancelar", color = PrimaryText)
                        }
                    }

                    Button(
                        onClick = { onAddCard(cardNumber, holderName, expiry, isDebit) },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = ActionGreen),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Guardar tarjeta", color = Color.White, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}