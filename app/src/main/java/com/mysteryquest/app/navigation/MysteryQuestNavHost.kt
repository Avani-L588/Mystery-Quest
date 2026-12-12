package com.mysteryquest.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.CategoryProgress
import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.Milestone2SampleCases
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.ui.screens.AllCasesFinishedScreen
import com.mysteryquest.app.ui.screens.HomeScreen
import com.mysteryquest.app.ui.screens.MysteryMapScreen
import com.mysteryquest.app.ui.screens.ProgressScreen
import com.mysteryquest.app.ui.screens.PuzzleCompletionScreen
import com.mysteryquest.app.ui.screens.PuzzleScreen
import com.mysteryquest.app.ui.screens.SplashScreen

/**
 * Defines the complete Compose Navigation graph for Mystery Quest.
 * Milestone 2 wires every screen using sample UI data; Milestones 3-6 will connect
 * the real Puzzle Engine, Hint Engine, Adaptive Difficulty Engine, and DataStore ViewModel.
 */
@Composable
fun MysteryQuestNavHost(
    navController: NavHostController = rememberNavController()
) {
    val sampleCases = remember { Milestone2SampleCases.sampleCases }
    val completedCount = sampleCases.count { it.status == CaseStatus.COMPLETED }
    val unlockedCount = sampleCases.count { it.status != CaseStatus.LOCKED }
    val lockedCount = sampleCases.count { it.status == CaseStatus.LOCKED }
    val earnedStars = sampleCases.sumOf { it.earnedStars }
    val sampleScore = earnedStars * 50

    NavHost(
        navController = navController,
        startDestination = NavRoutes.SPLASH
    ) {
        composable(NavRoutes.SPLASH) {
            SplashScreen(
                onFinished = {
                    navController.navigate(NavRoutes.HOME) {
                        popUpTo(NavRoutes.SPLASH) { inclusive = true }
                    }
                }
            )
        }

        composable(NavRoutes.HOME) {
            HomeScreen(
                currentScore = sampleScore,
                completedCount = completedCount,
                totalCount = sampleCases.size,
                earnedStars = earnedStars,
                onStartMystery = { navController.navigate(NavRoutes.MYSTERY_MAP) },
                onViewProgress = { navController.navigate(NavRoutes.PROGRESS) }
            )
        }

        composable(NavRoutes.MYSTERY_MAP) {
            MysteryMapScreen(
                cases = sampleCases,
                onCaseSelected = { puzzleId ->
                    navController.navigate(NavRoutes.puzzleRoute(puzzleId))
                },
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = NavRoutes.PUZZLE,
            arguments = listOf(navArgument(NavRoutes.PUZZLE_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            val puzzleId = backStackEntry.arguments?.getString(NavRoutes.PUZZLE_ARG).orEmpty()
            val caseItem = sampleCases.firstOrNull { it.puzzle.id == puzzleId } ?: sampleCases.first()

            PuzzleScreen(
                caseItem = caseItem,
                currentScore = sampleScore,
                alreadyCompleted = caseItem.status == CaseStatus.COMPLETED,
                onBack = { navController.popBackStack() },
                onPuzzleSolved = { solvedId ->
                    navController.navigate(NavRoutes.completionRoute(solvedId)) {
                        popUpTo(NavRoutes.PUZZLE) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = NavRoutes.COMPLETION,
            arguments = listOf(navArgument(NavRoutes.PUZZLE_ARG) { type = NavType.StringType })
        ) { backStackEntry ->
            val puzzleId = backStackEntry.arguments?.getString(NavRoutes.PUZZLE_ARG).orEmpty()
            val caseItem = sampleCases.firstOrNull { it.puzzle.id == puzzleId } ?: sampleCases.first()
            val nextOpenCase = sampleCases.firstOrNull {
                it.puzzle.id != puzzleId &&
                    (it.status == CaseStatus.UNLOCKED || it.status == CaseStatus.IN_PROGRESS)
            }

            PuzzleCompletionScreen(
                puzzle = caseItem.puzzle,
                pointsEarned = if (caseItem.status == CaseStatus.COMPLETED) 0 else caseItem.puzzle.basePoints,
                starsEarned = if (caseItem.earnedStars > 0) caseItem.earnedStars else 3,
                onContinueNext = {
                    if (nextOpenCase != null) {
                        navController.navigate(NavRoutes.puzzleRoute(nextOpenCase.puzzle.id)) {
                            popUpTo(NavRoutes.COMPLETION) { inclusive = true }
                        }
                    } else {
                        navController.navigate(NavRoutes.ALL_FINISHED) {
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
            val categoryProgress = PuzzleCategory.entries.map { category ->
                val catCases = sampleCases.filter { it.puzzle.category == category }
                CategoryProgress(
                    category = category,
                    completedCount = catCases.count { it.status == CaseStatus.COMPLETED },
                    totalCount = catCases.size,
                    earnedStars = catCases.sumOf { it.earnedStars },
                    maxStars = catCases.size * 3
                )
            }
            ProgressScreen(
                totalScore = sampleScore,
                completedCount = completedCount,
                totalCount = sampleCases.size,
                earnedStars = earnedStars,
                maxStars = sampleCases.size * 3,
                unlockedCount = unlockedCount,
                lockedCount = lockedCount,
                currentDifficulty = DifficultyLevel.EASY,
                categoryProgressList = categoryProgress,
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
                finalScore = sampleScore,
                totalStars = earnedStars,
                maxStars = sampleCases.size * 3,
                totalCompleted = completedCount,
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
