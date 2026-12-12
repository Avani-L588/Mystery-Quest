package com.mysteryquest.app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.mysteryquest.app.ui.screens.FoundationHomeScreen
import com.mysteryquest.app.ui.screens.FoundationMapPlaceholderScreen
import com.mysteryquest.app.ui.screens.FoundationProgressPlaceholderScreen
import com.mysteryquest.app.ui.screens.FoundationSplashScreen

/**
 * Defines the screen navigation graph for Mystery Quest.
 * Milestone 1 establishes the core routes (Splash -> Home -> Mystery Map / Progress).
 */
@Composable
fun MysteryQuestNavHost(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH
    ) {
        composable(NavRoutes.SPLASH) {
            FoundationSplashScreen(
                onFinished = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }
        composable(NavRoutes.HOME) {
            FoundationHomeScreen(
                onStartMystery = { navController.navigate(NavRoutes.MYSTERY_MAP) },
                onViewProgress = { navController.navigate(NavRoutes.PROGRESS) }
            )
        }
        composable(NavRoutes.MYSTERY_MAP) {
            FoundationMapPlaceholderScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(NavRoutes.PROGRESS) {
            FoundationProgressPlaceholderScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
