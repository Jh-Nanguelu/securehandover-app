package com.example.securehandover.features.protocol.presentation.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.RiskText

@Composable
fun FreezeActionFooter(onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(bottom = 12.dp, top = 2.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_flag),
            contentDescription = "Denunciar y congelar",
            tint = RiskText,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "Denunciar y congelar · adjuntar evidencia",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = RiskText
        )
    }
}

@Composable
fun FreezeHandoverDialog(
    visible: Boolean,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onConfirmFreeze: (String) -> Unit
) {
    if (!visible) return
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Denunciar y congelar traspaso", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Describe el motivo del problema o incumplimiento:", fontSize = 13.sp)
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    placeholder = { Text("Mínimo 10 caracteres...") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirmFreeze(reason.trim()) },
                enabled = reason.trim().length >= 10 && !isSubmitting,
                colors = ButtonDefaults.buttonColors(containerColor = RiskText)
            ) {
                Text("Congelar traspaso")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}