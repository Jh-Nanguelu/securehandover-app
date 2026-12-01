package com.example.securehandover.core.components.navigation

import androidx.annotation.DrawableRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.securehandover.R
import com.example.securehandover.core.navigation.Screen
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.BorderColor
import com.example.securehandover.core.ui.theme.SecondaryText
import com.example.securehandover.core.ui.theme.SurfaceColor

enum class TopLevelDestination(
    val route: String,
    val label: String,
    @DrawableRes val selectedIconRes: Int,
    @DrawableRes val unselectedIconRes: Int = selectedIconRes
) {
    EXPLORAR(
        route = Screen.Home.route,
        label = "Explorar",
        selectedIconRes = R.drawable.ic_compass
    ),
    TRASPASOS(
        route = Screen.HandoversList.route,
        label = "Traspasos",
        selectedIconRes = R.drawable.ic_handshake
    ),
    PUBLICAR(
        route = Screen.CreateListing.route,
        label = "Publicar",
        selectedIconRes = R.drawable.ic_plus_circle
    ),
    PERFIL(
        route = Screen.Profile.route,
        label = "Perfil",
        selectedIconRes = R.drawable.ic_user_round
    );

    companion object {
        val topLevelRoutes: Set<String> = entries.map { it.route }.toSet()
    }
}

@Composable
fun AppNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    modifier: Modifier = Modifier,
    destinations: List<TopLevelDestination> = TopLevelDestination.entries,
    selectedColor: Color = ActionGreen,
    unselectedColor: Color = SecondaryText,
    containerColor: Color = SurfaceColor
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = containerColor,
        shadowElevation = 0.dp
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(
                thickness = 1.dp,
                color = BorderColor
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(56.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                destinations.forEach { destination ->
                    val isSelected = currentRoute == destination.route
                    val contentColor = if (isSelected) selectedColor else unselectedColor

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                if (!isSelected) {
                                    onNavigate(destination.route)
                                }
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            painter = painterResource(
                                id = if (isSelected) destination.selectedIconRes else destination.unselectedIconRes
                            ),
                            contentDescription = destination.label,
                            tint = contentColor,
                            modifier = Modifier.size(20.dp)
                        )

                        Spacer(modifier = Modifier.height(3.dp))

                        Text(
                            text = destination.label,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                            color = contentColor,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}