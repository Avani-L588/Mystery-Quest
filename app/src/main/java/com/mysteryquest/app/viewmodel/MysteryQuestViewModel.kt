package com.mysteryquest.app.viewmodel

import androidx.lifecycle.ViewModel
import com.mysteryquest.app.data.models.ActivePuzzleState
import com.mysteryquest.app.data.models.AnswerFeedbackType
import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.CategoryProgress
import com.mysteryquest.app.data.models.CompletionSummary
import com.mysteryquest.app.data.models.MysteryCaseItem
import com.mysteryquest.app.data.models.MysteryQuestUiState
import com.mysteryquest.app.data.models.PlayerProgress
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.data.puzzles.PuzzleCatalog
import com.mysteryquest.app.game.scoring.AnswerValidator
import com.mysteryquest.app.game.scoring.ScoringEngine
import com.mysteryquest.app.game.scoring.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlin.math.max

/**
 * Coordinates gameplay state, answer evaluation, scoring, and screen data
 * for Mystery Quest using reactive [StateFlow].
 */
class MysteryQuestViewModel : ViewModel() {

    private val allPuzzles = PuzzleCatalog.allPuzzles

    private val _uiState = MutableStateFlow(
        buildUiState(
            progress = PlayerProgress(unlockedPuzzleIds = PuzzleCatalog.starterUnlockedIds)
        )
    )
    val uiState: StateFlow<MysteryQuestUiState> = _uiState.asStateFlow()

    /**
     * Opens an unlocked or completed case for gameplay. Returns true if allowed.
     */
    fun openCase(puzzleId: String): Boolean {
        val currentProgress = _uiState.value.progress
        val isAccessible = puzzleId in currentProgress.unlockedPuzzleIds ||
            puzzleId in currentProgress.completedPuzzleIds
        if (!isAccessible) return false

        val puzzle = PuzzleCatalog.findById(puzzleId) ?: return false
        val alreadyCompleted = puzzleId in currentProgress.completedPuzzleIds

        val updatedProgress = if (!alreadyCompleted) {
            currentProgress.copy(inProgressPuzzleId = puzzleId)
        } else {
            currentProgress
        }

        val initialFeedbackType = if (alreadyCompleted) {
            AnswerFeedbackType.ALREADY_COMPLETED
        } else {
            AnswerFeedbackType.NONE
        }
        val initialFeedbackMessage = if (alreadyCompleted) {
            "Case already solved! You may review or replay it without earning duplicate points."
        } else {
            ""
        }

        _uiState.value = buildUiState(
            progress = updatedProgress,
            activePuzzle = ActivePuzzleState(
                puzzle = puzzle,
                alreadyCompleted = alreadyCompleted,
                feedbackType = initialFeedbackType,
                feedbackMessage = initialFeedbackMessage
            ),
            lastCompletion = null
        )
        return true
    }

    fun onAnswerInputChanged(newText: String) {
        _uiState.update { state ->
            val active = state.activePuzzle ?: return@update state
            val resetFeedback = active.feedbackType == AnswerFeedbackType.EMPTY ||
                active.feedbackType == AnswerFeedbackType.INVALID
            state.copy(
                activePuzzle = active.copy(
                    answerInput = newText,
                    feedbackType = if (resetFeedback) AnswerFeedbackType.NONE else active.feedbackType,
                    feedbackMessage = if (resetFeedback) "" else active.feedbackMessage
                )
            )
        }
    }

    fun requestHint() {
        _uiState.update { state ->
            val active = state.activePuzzle ?: return@update state
            val nextCount = (active.unlockedHintCount + 1).coerceAtMost(active.puzzle.hints.size)
            state.copy(
                activePuzzle = active.copy(unlockedHintCount = nextCount)
            )
        }
    }

    /**
     * Validates the current answer, updates score/unlocks on success, and returns
     * true when the puzzle is solved so the UI can navigate to completion.
     */
    fun submitAnswer(): Boolean {
        val state = _uiState.value
        val active = state.activePuzzle ?: return false
        val puzzle = active.puzzle

        return when (val result = AnswerValidator.validate(puzzle, active.answerInput)) {
            ValidationResult.Empty -> {
                _uiState.update {
                    it.copy(
                        activePuzzle = active.copy(
                            feedbackType = AnswerFeedbackType.EMPTY,
                            feedbackMessage = "Please enter your detective answer before submitting."
                        )
                    )
                }
                false
            }

            is ValidationResult.Invalid -> {
                _uiState.update {
                    it.copy(
                        activePuzzle = active.copy(
                            feedbackType = AnswerFeedbackType.INVALID,
                            feedbackMessage = result.message
                        )
                    )
                }
                false
            }

            ValidationResult.Incorrect -> {
                _uiState.update {
                    it.copy(
                        activePuzzle = active.copy(
                            incorrectAttempts = active.incorrectAttempts + 1,
                            feedbackType = AnswerFeedbackType.INCORRECT,
                            feedbackMessage = "Not quite right. Re-read the clue carefully or request a hint."
                        )
                    )
                }
                false
            }

            ValidationResult.Correct -> {
                val evaluation = ScoringEngine.evaluate(
                    puzzle = puzzle,
                    incorrectAttempts = active.incorrectAttempts,
                    hintsUsed = active.unlockedHintCount,
                    alreadyCompleted = active.alreadyCompleted
                )

                val prevProgress = state.progress
                val updatedCompleted = prevProgress.completedPuzzleIds + puzzle.id
                val nextUnlocked = PuzzleCatalog.nextInCategory(puzzle.id)?.id
                val updatedUnlocked = buildSet {
                    addAll(prevProgress.unlockedPuzzleIds)
                    add(puzzle.id)
                    if (nextUnlocked != null) add(nextUnlocked)
                }

                val existingStars = prevProgress.puzzleStars[puzzle.id] ?: 0
                val updatedStars = prevProgress.puzzleStars.toMutableMap().apply {
                    put(puzzle.id, max(existingStars, evaluation.starsEarned))
                }

                val updatedProgress = prevProgress.copy(
                    completedPuzzleIds = updatedCompleted,
                    unlockedPuzzleIds = updatedUnlocked,
                    puzzleStars = updatedStars,
                    inProgressPuzzleId = if (prevProgress.inProgressPuzzleId == puzzle.id) null else prevProgress.inProgressPuzzleId,
                    totalScore = prevProgress.totalScore + evaluation.pointsAwarded
                )

                val summary = CompletionSummary(
                    puzzle = puzzle,
                    pointsEarned = evaluation.pointsAwarded,
                    starsEarned = evaluation.starsEarned,
                    wasAlreadyCompleted = active.alreadyCompleted
                )

                _uiState.value = buildUiState(
                    progress = updatedProgress,
                    activePuzzle = active.copy(
                        feedbackType = AnswerFeedbackType.CORRECT,
                        feedbackMessage = "Case cracked!"
                    ),
                    lastCompletion = summary
                )
                true
            }
        }
    }

    /**
     * Selects the next unlocked, unsolved puzzle so the player can continue gameplay.
     */
    fun findNextAvailablePuzzleId(excludePuzzleId: String? = null): String? {
        val progress = _uiState.value.progress
        return allPuzzles.firstOrNull { puzzle ->
            puzzle.id != excludePuzzleId &&
                puzzle.id in progress.unlockedPuzzleIds &&
                puzzle.id !in progress.completedPuzzleIds
        }?.id
    }

    private fun buildUiState(
        progress: PlayerProgress,
        activePuzzle: ActivePuzzleState? = null,
        lastCompletion: CompletionSummary? = null
    ): MysteryQuestUiState {
        val caseItems = allPuzzles.map { puzzle ->
            val status = when {
                puzzle.id in progress.completedPuzzleIds -> CaseStatus.COMPLETED
                puzzle.id == progress.inProgressPuzzleId -> CaseStatus.IN_PROGRESS
                puzzle.id in progress.unlockedPuzzleIds -> CaseStatus.UNLOCKED
                else -> CaseStatus.LOCKED
            }
            MysteryCaseItem(
                puzzle = puzzle,
                status = status,
                earnedStars = progress.puzzleStars[puzzle.id] ?: 0
            )
        }

        val catProgress = PuzzleCategory.entries.map { category ->
            val catCases = caseItems.filter { it.puzzle.category == category }
            CategoryProgress(
                category = category,
                completedCount = catCases.count { it.status == CaseStatus.COMPLETED },
                totalCount = catCases.size,
                earnedStars = catCases.sumOf { it.earnedStars },
                maxStars = catCases.size * 3
            )
        }

        return MysteryQuestUiState(
            progress = progress,
            cases = caseItems,
            categoryProgress = catProgress,
            activePuzzle = activePuzzle,
            lastCompletion = lastCompletion,
            isLoaded = true
        )
    }
}
