package com.mysteryquest.app.game.scoring

import com.mysteryquest.app.data.models.Puzzle
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Result of computing points and star ratings for a solved puzzle.
 */
data class ScoreEvaluation(
    val pointsAwarded: Int,
    val starsEarned: Int
)

/**
 * Deterministic scoring and star-rating calculator.
 * Enforces zero duplicate points when a puzzle has already been completed.
 */
object ScoringEngine {

    private const val HINT_POINT_PENALTY = 15
    private const val WRONG_ATTEMPT_PENALTY = 10
    private const val MIN_SCORE_FRACTION = 0.40

    fun evaluate(
        puzzle: Puzzle,
        incorrectAttempts: Int,
        hintsUsed: Int,
        alreadyCompleted: Boolean
    ): ScoreEvaluation {
        val stars = calculateStars(
            incorrectAttempts = incorrectAttempts,
            hintsUsed = hintsUsed
        )

        if (alreadyCompleted) {
            return ScoreEvaluation(
                pointsAwarded = 0,
                starsEarned = stars
            )
        }

        val penalty = (hintsUsed.coerceAtLeast(0) * HINT_POINT_PENALTY) +
            (incorrectAttempts.coerceAtLeast(0) * WRONG_ATTEMPT_PENALTY)
        val minFloor = (puzzle.basePoints * MIN_SCORE_FRACTION).roundToInt()
        val finalPoints = max(minFloor, puzzle.basePoints - penalty)

        return ScoreEvaluation(
            pointsAwarded = finalPoints,
            starsEarned = stars
        )
    }

    fun calculateStars(incorrectAttempts: Int, hintsUsed: Int): Int {
        return when {
            incorrectAttempts <= 0 && hintsUsed <= 0 -> 3
            incorrectAttempts <= 2 && hintsUsed <= 1 -> 2
            else -> 1
        }
    }
}
