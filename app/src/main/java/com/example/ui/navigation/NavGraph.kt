package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.ui.screens.*
import com.example.ui.viewmodel.LiveStreamViewModel
import com.example.ui.viewmodel.MainViewModel

@Composable
fun AuraLiveNavGraph(
    navController: NavHostController,
    mainViewModel: MainViewModel,
    liveViewModel: LiveStreamViewModel
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Splash.route
    ) {
        composable(Screen.Splash.route) {
            SplashScreen(
                viewModel = mainViewModel,
                onNavigate = { route ->
                    navController.navigate(route) {
                        popUpTo(Screen.Splash.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Onboarding.route) {
            OnboardingScreen(
                viewModel = mainViewModel,
                onFinishOnboarding = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Onboarding.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = mainViewModel,
                onNavigate = { route -> navController.navigate(route) }
            )
        }

        composable(Screen.Profile.route) {
            ProfileScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.StartLiveSetup.route) {
            StartLiveSetupScreen(
                liveViewModel = liveViewModel,
                onNavigateBack = { navController.popBackStack() },
                onStartLive = {
                    navController.navigate(Screen.LiveSimulator.route)
                }
            )
        }

        composable(Screen.LiveSimulator.route) {
            LiveSimulatorScreen(
                liveViewModel = liveViewModel,
                mainViewModel = mainViewModel,
                onEndLiveNavigateHome = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Home.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.AudienceControls.route) {
            AudienceControlsScreen(
                liveViewModel = liveViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CustomComments.route) {
            CustomCommentsScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CreatorTools.route) {
            CreatorToolsScreen(
                onNavigate = { route -> navController.navigate(route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SavedSessions.route) {
            SavedSessionsScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.CoinReward.route) {
            CoinRewardScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PremiumPro.route) {
            PremiumProScreen(
                onNavigateToPayment = { navController.navigate(Screen.SubscriptionPayment.route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.SubscriptionPayment.route) {
            SubscriptionPaymentScreen(
                viewModel = mainViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = mainViewModel,
                onNavigate = { route -> navController.navigate(route) },
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.PrivacyPolicy.route) {
            PrivacyPolicyScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.TermsOfService.route) {
            TermsOfServiceScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
