package com.example.securehandover.features.protocol.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.BorderColor
import com.example.securehandover.core.ui.theme.SurfaceColor
import com.example.securehandover.features.protocol.domain.model.ProtocolMeetingPoint

@Composable
fun GpsMapCard(
    meetingPoint: ProtocolMeetingPoint?,
    modifier: Modifier = Modifier
) {
    val lat = meetingPoint?.lat ?: 16.7516
    val lng = meetingPoint?.lng ?: -93.1030

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(210.dp)
            .clip(RoundedCornerShape(22.dp))
            .background(Color(0xFFF2F5F3))
            .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(22.dp))
    ) {
        InAppInteractiveMapView(
            latitude = lat,
            longitude = lng,
            interactive = false,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(SurfaceColor)
                .border(BorderStroke(1.dp, BorderColor), RoundedCornerShape(10.dp))
                .padding(horizontal = 10.dp, vertical = 4.dp)
        ) {
            Text(
                text = "Geocercado activo · radio < 15 m",
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = ActionGreen
            )
        }
    }
}