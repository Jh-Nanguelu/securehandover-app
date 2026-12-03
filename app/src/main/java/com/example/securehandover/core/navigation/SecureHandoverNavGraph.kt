package com.example.securehandover.core.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.securehandover.core.components.navigation.AppNavigationBar
import com.example.securehandover.core.components.navigation.TopLevelDestination
import com.example.securehandover.core.ui.theme.ActionGreen
import com.example.securehandover.core.ui.theme.SurfaceColor
import com.example.securehandover.features.auth.data.datasource.AuthLocalDataSource
import com.example.securehandover.features.auth.presentation.navigation.authGraph
import com.example.securehandover.features.auth.presentation.navigation.onboardingGraph
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.status.SessionStatus

@Composable
fun SecureHandoverNavGraph(
    navController: NavHostController = rememberNavController(),
    supabaseClient: SupabaseClient,
    authLocalDataSource: AuthLocalDataSource
) {
    var startRouteState by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        val savedToken = authLocalDataSource.getAccessToken()
        if (!savedToken.isNullOrBlank()) {
            startRouteState = Screen.Home.route
            return@LaunchedEffect
        }

        supabaseClient.auth.sessionStatus.collect { status ->
            if (startRouteState == null) {
                startRouteState = when (status) {
                    is SessionStatus.Authenticated -> Screen.Home.route
                    is SessionStatus.NotAuthenticated -> Screen.Onboarding.route
                    else -> null
                }
            }
        }
    }

    if (startRouteState == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(color = ActionGreen)
        }
        return
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showBottomBar = currentRoute in TopLevelDestination.topLevelRoutes

    Scaffold(
        containerColor = SurfaceColor,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (showBottomBar) {
                AppNavigationBar(
                    currentRoute = currentRoute,
                    onNavigate = { targetRoute ->
                        if (targetRoute == Screen.Home.route) {
                            navController.navigate(Screen.Home.route) {
                                popUpTo(navController.graph.startDestinationId) {
                                    inclusive = false
                                }
                                launchSingleTop = true
                            }
                        } else {
                            navController.navigate(targetRoute) {
                                popUpTo(Screen.Home.route) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startRouteState!!,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            onboardingGraph(navController)
            authGraph(navController = navController)
        }
    }
}