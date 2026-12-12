package com.mysteryquest.app.game.hints

/**
 * Outcome of evaluating a player's hint request using rule-based thresholds.
 */
sealed class HintRequestResult {
    data class Unlocked(
        val newUnlockedCount: Int,
        val hintLevel: Int,
        val message: String
    ) : HintRequestResult()

    data class BlockedBySequence(
        val reason: String
    ) : HintRequestResult()

    data object AllRevealed : HintRequestResult()
}

/**
 * Rule-based progressive hint system.
 * Uses deterministic thresholds over incorrect attempts, elapsed puzzle time,
 * and hints already shown (never trained AI/ML).
 */
object HintEngine {

    const val LEVEL_2_MIN_ATTEMPTS = 1
    const val LEVEL_2_MIN_SECONDS = 25L
    const val LEVEL_2_ASSISTED_SECONDS = 15L

    const val LEVEL_3_MIN_ATTEMPTS = 2
    const val LEVEL_3_MIN_SECONDS = 45L
    const val LEVEL_3_ASSISTED_SECONDS = 30L

    fun evaluateRequest(
        totalHints: Int,
        hintsAlreadyShown: Int,
        incorrectAttempts: Int,
        elapsedSeconds: Long,
        extraAssistanceMode: Boolean = false
    ): HintRequestResult {
        if (totalHints <= 0 || hintsAlreadyShown >= totalHints) {
            return HintRequestResult.AllRevealed
        }

        val level2Seconds = if (extraAssistanceMode) LEVEL_2_ASSISTED_SECONDS else LEVEL_2_MIN_SECONDS
        val level3Seconds = if (extraAssistanceMode) LEVEL_3_ASSISTED_SECONDS else LEVEL_3_MIN_SECONDS

        val nextLevel = hintsAlreadyShown + 1
        return when (nextLevel) {
            1 -> HintRequestResult.Unlocked(
                newUnlockedCount = 1,
                hintLevel = 1,
                message = "Hint Level 1 unlocked: Start with this gentle clue."
            )

            2 -> {
                val meetsThreshold = incorrectAttempts >= LEVEL_2_MIN_ATTEMPTS ||
                    elapsedSeconds >= level2Seconds
                if (meetsThreshold) {
                    HintRequestResult.Unlocked(
                        newUnlockedCount = 2,
                        hintLevel = 2,
                        message = "Hint Level 2 unlocked: A more specific direction."
                    )
                } else {
                    val remaining = (level2Seconds - elapsedSeconds).coerceAtLeast(1L)
                    HintRequestResult.BlockedBySequence(
                        reason = "Consider Hint 1 first—try an answer or wait ${remaining}s to unlock Hint 2."
                    )
                }
            }

            else -> {
                val meetsThreshold = incorrectAttempts >= LEVEL_3_MIN_ATTEMPTS ||
                    elapsedSeconds >= level3Seconds
                if (meetsThreshold) {
                    HintRequestResult.Unlocked(
                        newUnlockedCount = nextLevel,
                        hintLevel = nextLevel,
                        message = "Hint Level $nextLevel unlocked: Strongest clue without giving away the answer."
                    )
                } else {
                    val remaining = (level3Seconds - elapsedSeconds).coerceAtLeast(1L)
                    HintRequestResult.BlockedBySequence(
                        reason = "Try another answer (${LEVEL_3_MIN_ATTEMPTS} wrong attempts) or wait ${remaining}s to unlock Hint $nextLevel."
                    )
                }
            }
        }
    }

    /**
     * Suggests assistance automatically when the player struggles for a while
     * without having requested the next available clue yet.
     */
    fun shouldSuggestHint(
        totalHints: Int,
        hintsAlreadyShown: Int,
        incorrectAttempts: Int,
        elapsedSeconds: Long
    ): Boolean {
        if (hintsAlreadyShown >= totalHints) return false
        return when (hintsAlreadyShown) {
            0 -> incorrectAttempts >= 2 || elapsedSeconds >= 30L
            1 -> incorrectAttempts >= 3 || elapsedSeconds >= 50L
            2 -> incorrectAttempts >= 4 || elapsedSeconds >= 70L
            else -> false
        }
    }
}
