package com.example.securehandover.core.navigation

sealed class Screen(val route: String) {
    object Onboarding : Screen("onboarding_screen")
    object Login : Screen("login_screen")
    object Register : Screen("register_screen")
    object VerifyOtp : Screen("verify_otp/{email}") {
        fun createRoute(email: String) = "verify_otp/$email"
    }
    object Home : Screen("Home")
    object ProductDetail : Screen("product_detail/{listingId}") {
        fun createRoute(listingId: String) = "product_detail/$listingId"
    }
    object IdentityStep1 : Screen("identity_step_1")
    object IdentityStep2 : Screen("identity_step_2")
    object MakeOffer : Screen("make_offer/{listingId}") {
        fun createRoute(listingId: String) = "make_offer/$listingId"
    }
    object HandoverProtocolGps : Screen("handover_protocol_gps/{handoverId}") {
        fun createRoute(handoverId: String) = "handover_protocol_gps/$handoverId"
    }
    object ProtocolStep2 : Screen("protocol_step_2/{handoverId}") {
        fun createRoute(handoverId: String) = "protocol_step_2/$handoverId"
    }
    object ProtocolStep3 : Screen("protocol_step_3/{handoverId}") {
        fun createRoute(handoverId: String) = "protocol_step_3/$handoverId"
    }
    object ProtocolStep4 : Screen("protocol_step_4/{handoverId}") {
        fun createRoute(handoverId: String) = "protocol_step_4/$handoverId"
    }
    object ProtocolStep5 : Screen("protocol_step_5?handoverId={handoverId}") {
        fun createRoute(handoverId: String = "") = "protocol_step_5?handoverId=$handoverId"
    }
    object HandoversList : Screen("handovers_list")
    object CreateListing : Screen("create_listing")
    object ListingPreview : Screen("listing_preview")
    object Profile : Screen("profile")
    object EditProfile : Screen("edit_profile")
    object IdentitySecurity : Screen("identity_security")
    object MyListings : Screen("my_listings")
    object DigitalCertificates : Screen("digital_certificates")
    object PaymentMethods : Screen("payment_methods")
    object PrivacySettings : Screen("privacy_settings")
    object HelpCenter : Screen("help_center")
}
