package com.example.securehandover.features.profile.presentation.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.components.badges.AppStatusTag
import com.example.securehandover.core.ui.theme.*

@Composable
fun ProfileIdentityHeaderCard(
    displayName: String,
    locationZone: String,
    isIdentityVerified: Boolean,
    verificationStatus: String,
    onStatusTagClick: () -> Unit,
    onEditProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val badgeLabel = when {
        isIdentityVerified -> "Identidad verificada"
        verificationStatus == "in_review" -> "Identidad en revisión"
        else -> "Identidad pendiente · Verificar"
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceColor),
        border = BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = displayName,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = PrimaryText
                )
                Text(
                    text = locationZone,
                    fontSize = 13.sp,
                    color = SecondaryText
                )
            }

            AppStatusTag(
                text = badgeLabel,
                iconPainter = painterResource(id = R.drawable.ic_shield_check),
                containerColor = if (isIdentityVerified) ExitColor else Resume,
                contentColor = if (isIdentityVerified) ActionGreen else PrimaryText,
                iconSize = 15.dp,
                cornerRadius = 10.dp,
                modifier = Modifier.clickable(onClick = onStatusTagClick)
            )

            OutlinedButton(
                onClick = onEditProfileClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderColor),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = SurfaceColor,
                    contentColor = PrimaryText
                )
            ) {
                Text(
                    text = "Editar perfil",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}