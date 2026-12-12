package com.mysteryquest.app.data.models

/**
 * The three approved puzzle categories in Mystery Quest.
 */
enum class PuzzleCategory(val displayName: String) {
    RIDDLES("Riddles"),
    NUMBER_PUZZLES("Number Puzzles"),
    PATTERN_RECOGNITION("Pattern Recognition")
}

/**
 * Rule-based difficulty tiers used by the adaptive difficulty system.
 */
enum class DifficultyLevel(val displayName: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

/**
 * Visible state of each mystery case on the Mystery Map.
 */
enum class CaseStatus(val label: String) {
    LOCKED("Locked"),
    UNLOCKED("Unlocked"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

/**
 * Immutable definition of a single offline mystery puzzle.
 */
data class Puzzle(
    val id: String,
    val caseNumber: Int,
    val title: String,
    val category: PuzzleCategory,
    val difficulty: DifficultyLevel,
    val prompt: String,
    val acceptedAnswers: List<String>,
    val hints: List<String>,
    val explanation: String,
    val basePoints: Int
)

/**
 * UI representation of a case card on the Mystery Map.
 */
data class MysteryCaseItem(
    val puzzle: Puzzle,
    val status: CaseStatus,
    val earnedStars: Int
)

/**
 * Category-level progress summary shown on the Progress screen.
 */
data class CategoryProgress(
    val category: PuzzleCategory,
    val completedCount: Int,
    val totalCount: Int,
    val earnedStars: Int,
    val maxStars: Int
)

/**
 * Persistent game state tracking completed puzzles, stars, unlocks, and adaptive metrics.
 */
data class PlayerProgress(
    val completedPuzzleIds: Set<String> = emptySet(),
    val puzzleStars: Map<String, Int> = emptyMap(),
    val unlockedPuzzleIds: Set<String> = emptySet(),
    val inProgressPuzzleId: String? = null,
    val totalScore: Int = 0,
    val currentDifficulty: DifficultyLevel = DifficultyLevel.EASY,
    val consecutiveGoodSolves: Int = 0,
    val recentStruggles: Int = 0
)

/**
 * Feedback state displayed on the Puzzle Screen.
 */
enum class AnswerFeedbackType {
    NONE,
    EMPTY,
    INVALID,
    INCORRECT,
    CORRECT,
    ALREADY_COMPLETED
}

/**
 * Active state for the currently opened puzzle.
 */
data class ActivePuzzleState(
    val puzzle: Puzzle,
    val answerInput: String = "",
    val incorrectAttempts: Int = 0,
    val unlockedHintCount: Int = 0,
    val elapsedSeconds: Long = 0L,
    val hintStatusMessage: String = "",
    val isHintSuggested: Boolean = false,
    val feedbackType: AnswerFeedbackType = AnswerFeedbackType.NONE,
    val feedbackMessage: String = "",
    val alreadyCompleted: Boolean = false
)

/**
 * Result shown on the Puzzle Completion Screen after solving a puzzle.
 */
data class CompletionSummary(
    val puzzle: Puzzle,
    val pointsEarned: Int,
    val starsEarned: Int,
    val wasAlreadyCompleted: Boolean,
    val updatedDifficulty: DifficultyLevel = DifficultyLevel.EASY,
    val difficultyFeedback: String = ""
)

/**
 * Top-level immutable UI state exposed by [com.mysteryquest.app.viewmodel.MysteryQuestViewModel].
 */
data class MysteryQuestUiState(
    val progress: PlayerProgress = PlayerProgress(),
    val cases: List<MysteryCaseItem> = emptyList(),
    val categoryProgress: List<CategoryProgress> = emptyList(),
    val activePuzzle: ActivePuzzleState? = null,
    val lastCompletion: CompletionSummary? = null,
    val isLoaded: Boolean = false
) {
    val completedCount: Int get() = progress.completedPuzzleIds.size
    val totalCount: Int get() = cases.size
    val totalEarnedStars: Int get() = progress.puzzleStars.values.sum()
    val maxPossibleStars: Int get() = cases.size * 3
    val unlockedCount: Int get() = cases.count { it.status != CaseStatus.LOCKED }
    val lockedCount: Int get() = cases.count { it.status == CaseStatus.LOCKED }
    val allCasesCompleted: Boolean get() = totalCount > 0 && completedCount >= totalCount
}
