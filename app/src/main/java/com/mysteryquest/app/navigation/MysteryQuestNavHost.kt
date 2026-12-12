package com.mysteryquest.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mysteryquest.app.data.models.CompletionSummary
import com.mysteryquest.app.ui.screens.AllCasesFinishedScreen
import com.mysteryquest.app.ui.screens.HomeScreen
import com.mysteryquest.app.ui.screens.MysteryMapScreen
import com.mysteryquest.app.ui.screens.ProgressScreen
import com.mysteryquest.app.ui.screens.PuzzleCompletionScreen
import com.mysteryquest.app.ui.screens.PuzzleScreen
import com.mysteryquest.app.ui.screens.SplashScreen
import com.mysteryquest.app.viewmodel.MysteryQuestViewModel

/**
 * Defines the Compose Navigation graph connected to [MysteryQuestViewModel].
 */
@Composable
fun MysteryQuestNavHost(
    navController: NavHostController = rememberNavController(),
    viewModel: MysteryQuestViewModel = viewModel(
        factory = MysteryQuestViewModel.provideFactory(LocalContext.current)
    )
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH
    ) {
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                isDataLoaded = uiState.isLoaded,
                onFinished = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.HOME) {
            HomeScreen(
                currentScore = uiState.progress.totalScore,
                completedCount = uiState.completedCount,
                totalCount = uiState.totalCount,
                earnedStars = uiState.totalEarnedStars,
                onStartMystery = { navController.navigate(NavRoutes.MYSTERY_MAP) },
                onViewProgress = { navController.navigate(NavRoutes.PROGRESS) }
            )
        }

        composable(NavRoutes.MYSTERY_MAP) {
            MysteryMapScreen(
                cases = uiState.cases,
                onCaseSelected = { puzzleId ->
                    if (viewModel.openCase(puzzleId)) {
                        navController.navigate(NavRoutes.puzzleRoute(puzzleId))
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = NavRoutes.PUZZLE,
            arguments = listOf(navArgument(NavRoutes.PUZZLE_ARG) { type = NavType.StringType })
        ) {
            val activeState = uiState.activePuzzle
            if (activeState != null) {
                PuzzleScreen(
                    activeState = activeState,
                    currentScore = uiState.progress.totalScore,
                    onTickElapsedTime = viewModel::refreshElapsedTime,
                    onAnswerChange = viewModel::onAnswerInputChanged,
                    onSubmitAnswer = {
                        if (viewModel.submitAnswer()) {
                            navController.navigate(NavRoutes.completionRoute(activeState.puzzle.id)) {
                                popUpTo(NavRoutes.PUZZLE) { inclusive = true }
                            }
                        }
                    },
                    onRequestHint = viewModel::requestHint,
                    onBack = { navController.popBackStack() }
                )
            }
        }

        composable(
            route = NavRoutes.COMPLETION,
            arguments = listOf(navArgument(NavRoutes.PUZZLE_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            val puzzleId = backStackEntry.arguments?.getString(NavRoutes.PUZZLE_ARG).orEmpty()
            val fallbackCase = uiState.cases.firstOrNull { it.puzzle.id == puzzleId } ?: uiState.cases.first()
            val summary = uiState.lastCompletion ?: CompletionSummary(
                puzzle = fallbackCase.puzzle,
                pointsEarned = 0,
                starsEarned = fallbackCase.earnedStars.coerceAtLeast(1),
                wasAlreadyCompleted = true
            )

            PuzzleCompletionScreen(
                summary = summary,
                onContinueNext = {
                    val nextId = viewModel.findNextAvailablePuzzleId(excludePuzzleId = summary.puzzle.id)
                    if (uiState.allCasesCompleted || nextId == null) {
                        navController.navigate(NavRoutes.ALL_FINISHED) {
                            popUpTo(NavRoutes.COMPLETION) { inclusive = true }
                        }
                    } else if (viewModel.openCase(nextId)) {
                        navController.navigate(NavRoutes.puzzleRoute(nextId)) {
                            popUpTo(NavRoutes.COMPLETION) { inclusive = true }
                        }
                    }
                },
                onBackToMap = {
                    navController.popBackStack(NavRoutes.MYSTERY_MAP, inclusive = false)
                }
            )
        }

        composable(NavRoutes.PROGRESS) {
            ProgressScreen(
                totalScore = uiState.progress.totalScore,
                completedCount = uiState.completedCount,
                totalCount = uiState.totalCount,
                earnedStars = uiState.totalEarnedStars,
                maxStars = uiState.maxPossibleStars,
                unlockedCount = uiState.unlockedCount,
                lockedCount = uiState.lockedCount,
                currentDifficulty = uiState.progress.currentDifficulty,
                categoryProgressList = uiState.categoryProgress,
                onReturnToGameplay = {
                    navController.navigate(NavRoutes.MYSTERY_MAP) {
                        popUpTo(NavRoutes.HOME)
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(NavRoutes.ALL_FINISHED) {
            AllCasesFinishedScreen(
                finalScore = uiState.progress.totalScore,
                totalStars = uiState.totalEarnedStars,
                maxStars = uiState.maxPossibleStars,
                totalCompleted = uiState.completedCount,
                onRevisitMap = {
                    navController.popBackStack(NavRoutes.MYSTERY_MAP, inclusive = false)
                },
                onBackHome = {
                    navController.popBackStack(NavRoutes.HOME, inclusive = false)
                }
            )
        }
    }
}
