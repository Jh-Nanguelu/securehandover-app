package com.example.securehandover.features.protocol.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.BorderColor
import com.example.securehandover.core.ui.theme.SecondaryText

@Composable
fun ProtocolProgressBar(
    activeStep: Int,
    modifier: Modifier = Modifier
) {
    val steps = listOf(
        Triple(1, "GPS", R.drawable.ic_map_pin),
        Triple(2, "Biometría", R.drawable.ic_fingerprint),
        Triple(3, "Fotos", R.drawable.ic_camera),
        Triple(4, "Voz", R.drawable.ic_mic)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        steps.forEach { (stepNumber, title, iconRes) ->
            val isCompleted = stepNumber < activeStep
            val isCurrentOrDone = stepNumber <= activeStep
            val barColor = if (isCurrentOrDone) ActionGreen else BorderColor
            val textColor = if (isCurrentOrDone) ActionGreen else SecondaryText
            val label = when {
                isCompleted -> "0$stepNumber · $title ✓"
                activeStep > 1 -> "0$stepNumber · $title"
                else -> title
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(barColor)
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (activeStep == 1) {
                        Icon(
                            painter = painterResource(id = iconRes),
                            contentDescription = null,
                            tint = textColor,
                            modifier = Modifier.size(12.dp)
                        )
                    }
                    Text(
                        text = label,
                        fontSize = 11.sp,
                        fontWeight = if (isCurrentOrDone) FontWeight.SemiBold else FontWeight.Normal,
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}