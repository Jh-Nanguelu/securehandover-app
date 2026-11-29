package com.example.securehandover.features.auth.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.securehandover.core.components.scaffold.AppScaffold
import com.example.securehandover.core.navigation.Screen
import com.example.securehandover.features.auth.presentation.screens.LoginScreen
import com.example.securehandover.features.auth.presentation.screens.RegisterScreen
import com.example.securehandover.features.auth.presentation.screens.VerifyOtpScreen
import com.example.securehandover.features.auth.presentation.viewmodel.AuthViewModel
import com.example.securehandover.features.handovers.presentation.screens.HandoversListScreen
import com.example.securehandover.features.handovers.presentation.screens.RealHandoversScreen
import com.example.securehandover.features.identity.presentation.screens.IdentityVerificationStep1Screen
import com.example.securehandover.features.identity.presentation.screens.IdentityVerificationStep2Screen
import com.example.securehandover.features.identity.presentation.viewmodel.IdentityViewModel
import com.example.securehandover.features.listing.presentation.screens.CreateListingScreen
import com.example.securehandover.features.listing.presentation.screens.ListingPreviewScreen
import com.example.securehandover.features.listing.presentation.viewmodel.ListingViewModel
import com.example.securehandover.features.offer.presentation.screens.MakeOfferScreen
import com.example.securehandover.features.onboarding.presentation.screens.OnboardingScreen
import com.example.securehandover.features.profile.presentation.screens.ProfileScreen
import com.example.securehandover.features.profile.presentation.screens.DigitalCertificatesScreen
import com.example.securehandover.features.profile.presentation.screens.HelpCenterScreen
import com.example.securehandover.features.profile.presentation.screens.IdentitySecurityScreen
import com.example.securehandover.features.profile.presentation.screens.MyListingsScreen
import com.example.securehandover.features.profile.presentation.screens.PaymentMethodsScreen
import com.example.securehandover.features.profile.presentation.screens.PrivacySettingsScreen
import com.example.securehandover.features.protocol.presentation.screens.HandoverCertificateScreen
import com.example.securehandover.features.protocol.presentation.screens.HandoverProtocolGpsScreen
import com.example.securehandover.features.protocol.presentation.screens.HandoverProtocolStep2Screen
import com.example.securehandover.features.protocol.presentation.screens.HandoverProtocolStep3Screen
import com.example.securehandover.features.protocol.presentation.screens.HandoverProtocolStep4Screen
import io.github.jan.supabase.SupabaseClient

fun NavGraphBuilder.onboardingGraph(navController: NavController){
    composable(route = Screen.Onboarding.route){
        AppScaffold(
            showBackButton = false
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)){
                OnboardingScreen(
                    onFinishOnboarding = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(Screen.Onboarding.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}

fun NavGraphBuilder.authGraph(
    navController: NavController,
    supabaseClient: SupabaseClient
){
    var isIdentityVerified by mutableStateOf(false)

    fun handleBottomNav(targetRoute: String) {
        when (targetRoute) {
            "explorar" -> {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "traspasos" -> {
                navController.navigate(Screen.HandoversList.route) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "publicar" -> {
                navController.navigate(Screen.CreateListing.route) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
            "mis_publicaciones" -> {
                navController.navigate(Screen.MyListings.route) {
                    launchSingleTop = true
                }
            }
            "identity_security" -> {
                navController.navigate(Screen.IdentitySecurity.route) {
                    launchSingleTop = true
                }
            }
            "digital_certificates" -> {
                navController.navigate(Screen.DigitalCertificates.route) {
                    launchSingleTop = true
                }
            }
            "payment_methods" -> {
                navController.navigate(Screen.PaymentMethods.route) {
                    launchSingleTop = true
                }
            }
            "perfil" -> {
                navController.navigate(Screen.Profile.route) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
        }
    }

    composable(route = Screen.Login.route){
        val viewModel: AuthViewModel = hiltViewModel()

        AppScaffold(
            showBackButton = false
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)){
                LoginScreen(
                    viewModel = viewModel,
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onNavigateToRegister = {
                        navController.navigate(Screen.Register.route)
                    }
                )
            }
        }
    }

    composable(route = Screen.Register.route){
        val viewModel: AuthViewModel = hiltViewModel()

        AppScaffold(
            showBackButton = true,
            onBackClick = {
                viewModel.clearError()
                navController.popBackStack()
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)){
                RegisterScreen(
                    viewModel = viewModel,
                    onNavigateToVerify = { email ->
                        navController.navigate(Screen.VerifyOtp.createRoute(email))
                    },
                    onNavigateToLogin = {
                        viewModel.clearError()
                        navController.popBackStack()
                    },
                    onNavigateToHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Register.route) { inclusive = true }
                        }
                    }
                )
            }
        }
    }

    composable(
        route = Screen.VerifyOtp.route,
        arguments = listOf(navArgument("email") { type = NavType.StringType })
    ) { backStackEntry ->
        val email = backStackEntry.arguments?.getString("email") ?: ""
        val parentEntry = remember(backStackEntry) {
            runCatching { navController.getBackStackEntry(Screen.Register.route) }.getOrNull()
        }
        val viewModel: AuthViewModel = if (parentEntry != null) {
            hiltViewModel(parentEntry)
        } else {
            hiltViewModel()
        }
        val uiState by viewModel.uiState.collectAsState()

        LaunchedEffect(uiState.isSuccess) {
            if (uiState.isSuccess) {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Register.route) { inclusive = true }
                }
            }
        }

        AppScaffold(
            showBackButton = true,
            onBackClick = {
                viewModel.resetVerificationState()
                navController.popBackStack()
            }
        ) { innerPadding ->
            Box(modifier = Modifier.padding(innerPadding)){
                VerifyOtpScreen(
                    email = email,
                    isLoading = uiState.isLoading,
                    errorMessage = uiState.errorMessage,
                    onVerifyClicked = { digits ->
                        viewModel.onVerifyClicked(email, digits)
                    },
                    onBackToLogin = {
                        viewModel.resetVerificationState()
                        navController.popBackStack(Screen.Login.route, false)
                    },
                    onBackClicked = {
                        viewModel.resetVerificationState()
                        navController.popBackStack()
                    }
                )
            }
        }
    }

    composable(route = Screen.Home.route) {
        val viewModel: AuthViewModel = hiltViewModel()

        com.example.securehandover.features.home.presentation.screens.HomeScreen(
            viewModel = viewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onLogoutClick = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            },
            onProductClick = { listingId ->
                navController.navigate(Screen.ProductDetail.createRoute(listingId))
            },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.Profile.route) {
        val viewModel: AuthViewModel = hiltViewModel()

        ProfileScreen(
            viewModel = viewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onLogoutClick = {
                navController.navigate(Screen.Login.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            },
            onVerifyIdentityClick = {
                navController.navigate(Screen.IdentityStep1.route)
            },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.MyListings.route) {
        MyListingsScreen(
            onBackClick = { navController.popBackStack() },
            onPreviewClick = { listingId ->
                navController.navigate(Screen.ProductDetail.createRoute(listingId))
            },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.IdentitySecurity.route) {
        val viewModel: AuthViewModel = hiltViewModel()
        val identityStatus by viewModel.identityStatus.collectAsState()
        val userProfile by viewModel.userProfile.collectAsState()

        LaunchedEffect(viewModel) {
            viewModel.loadProfile()
            viewModel.loadIdentityStatus()
        }

        IdentitySecurityScreen(
            isVerified = identityStatus?.first ?: (userProfile?.isIdentityVerified == true),
            verificationStatus = identityStatus?.second ?: "unsubmitted",
            onVerifyIdentityClick = { navController.navigate(Screen.IdentityStep1.route) },
            onBackClick = { navController.popBackStack() },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.DigitalCertificates.route) {
        DigitalCertificatesScreen(
            onBackClick = { navController.popBackStack() },
            onGoToHandoversClick = { navController.navigate(Screen.HandoversList.route) },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.PaymentMethods.route) {
        PaymentMethodsScreen(
            onBackClick = { navController.popBackStack() },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.PrivacySettings.route) {
        PrivacySettingsScreen(
            onBackClick = { navController.popBackStack() },
            onSavePreferencesClick = { navController.popBackStack() },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.HelpCenter.route) {
        HelpCenterScreen(
            onBackClick = { navController.popBackStack() },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.HandoversList.route) {
        RealHandoversScreen(
            onBackClick = { navController.popBackStack() },
            onContinueProtocolClick = { handoverId ->
                navController.navigate(Screen.HandoverProtocolGps.createRoute(handoverId))
            },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.CreateListing.route) { backStackEntry ->
        val parentEntry = remember(backStackEntry) {
            runCatching { navController.getBackStackEntry(Screen.CreateListing.route) }.getOrNull()
        }
        val listingViewModel: ListingViewModel = if (parentEntry != null) {
            hiltViewModel(parentEntry)
        } else {
            hiltViewModel()
        }

        CreateListingScreen(
            viewModel = listingViewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onPreviewClick = {
                navController.navigate(Screen.ListingPreview.route)
            },
            onSaveDraftClick = {
                navController.navigate(Screen.MyListings.route) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                }
            },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(route = Screen.ListingPreview.route) { backStackEntry ->
        val parentEntry = remember(backStackEntry) {
            runCatching { navController.getBackStackEntry(Screen.CreateListing.route) }.getOrNull()
        }
        val listingViewModel: ListingViewModel = if (parentEntry != null) {
            hiltViewModel(parentEntry)
        } else {
            hiltViewModel()
        }

        ListingPreviewScreen(
            viewModel = listingViewModel,
            onBackClick = {
                navController.popBackStack()
            },
            onPublishSuccess = {
                navController.navigate(Screen.MyListings.route) {
                    popUpTo(Screen.Home.route) { inclusive = false }
                }
            },
            onEditClick = {
                navController.popBackStack()
            },
            onNavigateToRoute = { route -> handleBottomNav(route) }
        )
    }

    composable(
        route = Screen.ProductDetail.route,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType })
    ) { backStackEntry ->
        val authViewModel: AuthViewModel = hiltViewModel()
        val identityStatus by authViewModel.identityStatus.collectAsState()

        LaunchedEffect(Unit) { authViewModel.loadIdentityStatus() }

        com.example.securehandover.features.product.presentation.screens.ProductDetailScreen(
            listingId = backStackEntry.arguments?.getString("listingId").orEmpty(),
            onBackClick = { navController.popBackStack() },
            onMakeOfferClick = {
                val listingId = backStackEntry.arguments?.getString("listingId").orEmpty()
                authViewModel.refreshIdentityStatus { verified ->
                    if (verified) {
                        navController.navigate(Screen.MakeOffer.createRoute(listingId))
                    } else {
                        navController.navigate(Screen.IdentityStep1.route)
                    }
                }
            }
        )
    }

    composable(route = Screen.IdentityStep1.route) { backStackEntry ->
        val identityViewModel: IdentityViewModel = hiltViewModel(backStackEntry)
        IdentityVerificationStep1Screen(
            viewModel = identityViewModel,
            onBackClick = { navController.popBackStack() },
            onScanIneClick = { navController.navigate(Screen.IdentityStep2.route) }
        )
    }

    composable(route = Screen.IdentityStep2.route) { backStackEntry ->
        val step1Entry = remember(backStackEntry) {
            runCatching { navController.getBackStackEntry(Screen.IdentityStep1.route) }.getOrNull()
        }
        val identityViewModel: IdentityViewModel = if (step1Entry != null) hiltViewModel(step1Entry) else hiltViewModel()
        IdentityVerificationStep2Screen(
            viewModel = identityViewModel,
            onBackClick = { navController.popBackStack() },
            onSubmitted = {
                navController.navigate(Screen.IdentitySecurity.route) {
                    popUpTo(Screen.Profile.route) { inclusive = false }
                    launchSingleTop = true
                }
            }
        )
    }

    composable(
        route = Screen.MakeOffer.route,
        arguments = listOf(navArgument("listingId") { type = NavType.StringType })
    ) { backStackEntry ->
        val listingId = backStackEntry.arguments?.getString("listingId").orEmpty()
        MakeOfferScreen(
            listingId = listingId,
            onBackClick = { navController.popBackStack() },
            onReviewOfferClick = { navController.navigate(Screen.HandoversList.route) }
        )
    }

    composable(
        route = Screen.HandoverProtocolGps.route,
        arguments = listOf(navArgument("handoverId") { type = NavType.StringType })
    ) { backStackEntry ->
        val handoverId = backStackEntry.arguments?.getString("handoverId").orEmpty()
        HandoverProtocolGpsScreen(
            handoverId = handoverId,
            onBackClick = { navController.popBackStack() },
            onContinueClick = { navController.navigate(Screen.ProtocolStep2.createRoute(handoverId)) }
        )
    }

    composable(
        route = Screen.ProtocolStep2.route,
        arguments = listOf(navArgument("handoverId") { type = NavType.StringType })
    ) { backStackEntry ->
        val handoverId = backStackEntry.arguments?.getString("handoverId").orEmpty()

        HandoverProtocolStep2Screen(
            handoverId = handoverId,
            onBackClick = {
                navController.popBackStack()
            },
            onContinueClick = {
                navController.navigate(Screen.ProtocolStep3.createRoute(handoverId))
            }
        )
    }

    composable(
        route = Screen.ProtocolStep3.route,
        arguments = listOf(navArgument("handoverId") { type = NavType.StringType })
    ) { backStackEntry ->
        val handoverId = backStackEntry.arguments?.getString("handoverId").orEmpty()
        HandoverProtocolStep3Screen(
            handoverId = handoverId,
            onBackClick = { navController.popBackStack() },
            onContinueClick = { navController.navigate(Screen.ProtocolStep4.createRoute(handoverId)) }
        )
    }

    composable(
        route = Screen.ProtocolStep4.route,
        arguments = listOf(navArgument("handoverId") { type = NavType.StringType })
    ) { backStackEntry ->
        val handoverId = backStackEntry.arguments?.getString("handoverId").orEmpty()
        HandoverProtocolStep4Screen(
            handoverId = handoverId,
            onBackClick = { navController.popBackStack() },
            onFinishHandoverClick = { navController.navigate(Screen.ProtocolStep5.route) }
        )
    }

    composable(route = Screen.ProtocolStep5.route) {
        HandoverCertificateScreen(
            onBackClick = {
                navController.popBackStack()
            },
            onReturnHomeClick = {
                navController.navigate(Screen.Home.route) {
                    popUpTo(Screen.Home.route) { inclusive = true }
                }
            }
        )
    }
}
