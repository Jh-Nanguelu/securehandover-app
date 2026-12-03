package com.example.securehandover.core.components.scaffold

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.size
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.securehandover.R
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.PrimaryText
import com.example.securehandover.core.ui.theme.SurfaceColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String = "SecureHandover",
    showBackButton: Boolean = true,
    onBackClick: () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val titleContent: @Composable () -> Unit = {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = PrimaryText
        )
    }

    val actionsContent: @Composable () -> Unit = {
        IconButton(onClick = {}) {
            Icon(
                painter = painterResource(id = R.drawable.ic_shield_check),
                contentDescription = "Seguridad",
                tint = ActionGreen,
                modifier = Modifier.size(22.dp)
            )
        }
    }

    Scaffold(
        containerColor = SurfaceColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            if (showBackButton) {
                CenterAlignedTopAppBar(
                    expandedHeight = 52.dp,
                    windowInsets = TopAppBarDefaults.windowInsets,
                    title = titleContent,
                    navigationIcon = {
                        IconButton(onClick = onBackClick) {
                            Icon(
                                painter = painterResource(id = R.drawable.ic_arrow_left),
                                contentDescription = "Regresar",
                                tint = PrimaryText,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    actions = { actionsContent() },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = SurfaceColor
                    )
                )
            } else {
                TopAppBar(
                    expandedHeight = 52.dp,
                    windowInsets = TopAppBarDefaults.windowInsets,
                    title = titleContent,
                    actions = { actionsContent() },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = SurfaceColor
                    )
                )
            }
        },
        bottomBar = bottomBar
    ) { innerPadding ->
        content(innerPadding)
    }
}