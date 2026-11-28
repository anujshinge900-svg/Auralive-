package com.example.ui.navigation

sealed class Screen(val route: String) {
    object Splash : Screen("splash")
    object Onboarding : Screen("onboarding")
    object Home : Screen("home")
    object Profile : Screen("profile")
    object StartLiveSetup : Screen("start_live_setup")
    object LiveSimulator : Screen("live_simulator")
    object AudienceControls : Screen("audience_controls")
    object CustomComments : Screen("custom_comments")
    object CreatorTools : Screen("creator_tools")
    object SavedSessions : Screen("saved_sessions")
    object CoinReward : Screen("coin_reward")
    object PremiumPro : Screen("premium_pro")
    object SubscriptionPayment : Screen("subscription_payment")
    object Settings : Screen("settings")
    object PrivacyPolicy : Screen("privacy_policy")
    object TermsOfService : Screen("terms_of_service")
}
