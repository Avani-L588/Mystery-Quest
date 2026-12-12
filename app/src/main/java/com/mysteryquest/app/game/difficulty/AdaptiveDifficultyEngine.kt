package com.mysteryquest.app.game.difficulty

import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.Puzzle

/**
 * Result of evaluating a completed puzzle for adaptive difficulty updates.
 */
data class DifficultyAdjustment(
    val previousDifficulty: DifficultyLevel,
    val newDifficulty: DifficultyLevel,
    val newConsecutiveGoodSolves: Int,
    val newRecentStruggles: Int,
    val offerMoreAssistance: Boolean,
    val reasonMessage: String
)

/**
 * Selection result for the next recommended puzzle.
 */
data class NextPuzzleSelection(
    val puzzle: Puzzle,
    val usedFallbackDifficulty: Boolean
)

/**
 * Deterministic, transparent rule-based adaptive difficulty engine (not ML/AI).
 */
object AdaptiveDifficultyEngine {

    const val STREAK_TO_INCREASE = 3
    const val GOOD_MAX_WRONG_ATTEMPTS = 1
    const val GOOD_MAX_HINTS = 1
    const val GOOD_MAX_SECONDS = 60L

    const val STRUGGLE_WRONG_ATTEMPTS = 3
    const val LONG_SOLVE_SECONDS = 90L

    fun evaluateCompletion(
        currentDifficulty: DifficultyLevel,
        consecutiveGoodSolves: Int,
        recentStruggles: Int,
        incorrectAttempts: Int,
        hintsUsed: Int,
        elapsedSeconds: Long,
        wasAlreadyCompleted: Boolean,
        remainingUnsolvedPuzzles: List<Puzzle>
    ): DifficultyAdjustment {
        if (wasAlreadyCompleted) {
            return DifficultyAdjustment(
                previousDifficulty = currentDifficulty,
                newDifficulty = currentDifficulty,
                newConsecutiveGoodSolves = consecutiveGoodSolves,
                newRecentStruggles = recentStruggles,
                offerMoreAssistance = false,
                reasonMessage = "Replayed case: adaptive difficulty unchanged (${currentDifficulty.displayName})."
            )
        }

        val isStrongPerformance = incorrectAttempts <= GOOD_MAX_WRONG_ATTEMPTS &&
            hintsUsed <= GOOD_MAX_HINTS &&
            elapsedSeconds <= GOOD_MAX_SECONDS

        val isHeavyAssistance = hintsUsed >= 2 || elapsedSeconds >= LONG_SOLVE_SECONDS
        val isStruggle = incorrectAttempts >= STRUGGLE_WRONG_ATTEMPTS ||
            (incorrectAttempts >= 2 && hintsUsed >= 2) ||
            (hintsUsed >= 3 && elapsedSeconds >= LONG_SOLVE_SECONDS)

        if (isStrongPerformance) {
            val nextStreak = consecutiveGoodSolves + 1
            if (nextStreak >= STREAK_TO_INCREASE && currentDifficulty != DifficultyLevel.HARD) {
                val steppedUp = stepUp(currentDifficulty)
                val hasTargetUnsolved = remainingUnsolvedPuzzles.any { it.difficulty == steppedUp }
                if (hasTargetUnsolved) {
                    return DifficultyAdjustment(
                        previousDifficulty = currentDifficulty,
                        newDifficulty = steppedUp,
                        newConsecutiveGoodSolves = 0,
                        newRecentStruggles = 0,
                        offerMoreAssistance = false,
                        reasonMessage = "3 consecutive strong solves! Difficulty increased to ${steppedUp.displayName}."
                    )
                }
            }
            return DifficultyAdjustment(
                previousDifficulty = currentDifficulty,
                newDifficulty = currentDifficulty,
                newConsecutiveGoodSolves = nextStreak,
                newRecentStruggles = 0,
                offerMoreAssistance = false,
                reasonMessage = if (currentDifficulty == DifficultyLevel.HARD) {
                    "Strong solve! Maintaining ${currentDifficulty.displayName} difficulty."
                } else {
                    "Strong solve ($nextStreak/$STREAK_TO_INCREASE toward next tier). Maintaining ${currentDifficulty.displayName}."
                }
            )
        }

        if (isStruggle) {
            val nextStruggles = recentStruggles + 1
            val shouldReduce = (incorrectAttempts >= STRUGGLE_WRONG_ATTEMPTS || nextStruggles >= 2) &&
                currentDifficulty != DifficultyLevel.EASY
            if (shouldReduce) {
                val steppedDown = stepDown(currentDifficulty)
                val hasEasierUnsolved = remainingUnsolvedPuzzles.any { it.difficulty == steppedDown }
                if (hasEasierUnsolved) {
                    return DifficultyAdjustment(
                        previousDifficulty = currentDifficulty,
                        newDifficulty = steppedDown,
                        newConsecutiveGoodSolves = 0,
                        newRecentStruggles = nextStruggles,
                        offerMoreAssistance = true,
                        reasonMessage = "Challenging round detected. Next puzzle adjusted to ${steppedDown.displayName} with extra clue assistance."
                    )
                }
            }
            return DifficultyAdjustment(
                previousDifficulty = currentDifficulty,
                newDifficulty = currentDifficulty,
                newConsecutiveGoodSolves = 0,
                newRecentStruggles = nextStruggles,
                offerMoreAssistance = true,
                reasonMessage = "Extra assistance enabled for upcoming cases. Difficulty remains ${currentDifficulty.displayName}."
            )
        }

        // Average performance
        return DifficultyAdjustment(
            previousDifficulty = currentDifficulty,
            newDifficulty = currentDifficulty,
            newConsecutiveGoodSolves = 0,
            newRecentStruggles = if (isHeavyAssistance) recentStruggles + 1 else 0,
            offerMoreAssistance = isHeavyAssistance,
            reasonMessage = if (isHeavyAssistance) {
                "Steady solve with extra clues—maintaining ${currentDifficulty.displayName} with supportive hints."
            } else {
                "Steady performance—maintaining ${currentDifficulty.displayName} difficulty."
            }
        )
    }

    /**
     * Selects the next unsolved puzzle matching [targetDifficulty] first,
     * preferring already-unlocked puzzles and gracefully falling back to
     * nearest available difficulties so the player is never trapped.
     */
    fun selectNextPuzzle(
        allPuzzles: List<Puzzle>,
        completedPuzzleIds: Set<String>,
        unlockedPuzzleIds: Set<String>,
        targetDifficulty: DifficultyLevel,
        excludePuzzleId: String? = null
    ): NextPuzzleSelection? {
        val unsolved = allPuzzles.filter {
            it.id !in completedPuzzleIds && it.id != excludePuzzleId
        }
        if (unsolved.isEmpty()) return null

        val priorityOrder = when (targetDifficulty) {
            DifficultyLevel.EASY -> listOf(DifficultyLevel.EASY, DifficultyLevel.MEDIUM, DifficultyLevel.HARD)
            DifficultyLevel.MEDIUM -> listOf(DifficultyLevel.MEDIUM, DifficultyLevel.EASY, DifficultyLevel.HARD)
            DifficultyLevel.HARD -> listOf(DifficultyLevel.HARD, DifficultyLevel.MEDIUM, DifficultyLevel.EASY)
        }

        for ((index, tier) in priorityOrder.withIndex()) {
            val tierPuzzles = unsolved.filter { it.difficulty == tier }
            if (tierPuzzles.isNotEmpty()) {
                val chosen = tierPuzzles.firstOrNull { it.id in unlockedPuzzleIds }
                    ?: tierPuzzles.first()
                return NextPuzzleSelection(
                    puzzle = chosen,
                    usedFallbackDifficulty = index > 0
                )
            }
        }
        return null
    }

    private fun stepUp(current: DifficultyLevel): DifficultyLevel = when (current) {
        DifficultyLevel.EASY -> DifficultyLevel.MEDIUM
        DifficultyLevel.MEDIUM -> DifficultyLevel.HARD
        DifficultyLevel.HARD -> DifficultyLevel.HARD
    }

    private fun stepDown(current: DifficultyLevel): DifficultyLevel = when (current) {
        DifficultyLevel.EASY -> DifficultyLevel.EASY
        DifficultyLevel.MEDIUM -> DifficultyLevel.EASY
        DifficultyLevel.HARD -> DifficultyLevel.MEDIUM
    }
}
