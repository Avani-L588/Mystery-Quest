package com.mysteryquest.app.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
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
import com.mysteryquest.app.data.repository.DataStoreProgressRepository
import com.mysteryquest.app.data.repository.InMemoryProgressStorage
import com.mysteryquest.app.data.repository.ProgressStorage
import com.mysteryquest.app.game.difficulty.AdaptiveDifficultyEngine
import com.mysteryquest.app.game.hints.HintEngine
import com.mysteryquest.app.game.hints.HintRequestResult
import com.mysteryquest.app.game.scoring.AnswerValidator
import com.mysteryquest.app.game.scoring.ScoringEngine
import com.mysteryquest.app.game.scoring.ValidationResult
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlin.math.max

/**
 * Coordinates gameplay state, answer evaluation, progressive hints,
 * adaptive difficulty, and local DataStore progress persistence via [StateFlow].
 */
class MysteryQuestViewModel(
    private val progressStorage: ProgressStorage = InMemoryProgressStorage(),
    private val timeProvider: () -> Long = { System.currentTimeMillis() },
    private val persistenceScope: CoroutineScope? = null
) : ViewModel() {

    private val allPuzzles = PuzzleCatalog.allPuzzles
    private var activePuzzleStartTimeMs: Long = 0L
    private val persistMutex = Mutex()

    private val _uiState = MutableStateFlow(
        if (progressStorage is InMemoryProgressStorage) {
            buildUiState(
                progress = progressStorage.initialProgress,
                isLoaded = true
            )
        } else {
            buildUiState(
                progress = PlayerProgress(unlockedPuzzleIds = PuzzleCatalog.starterUnlockedIds),
                isLoaded = false
            )
        }
    )
    val uiState: StateFlow<MysteryQuestUiState> = _uiState.asStateFlow()

    init {
        if (progressStorage !is InMemoryProgressStorage) {
            val scope = persistenceScope ?: viewModelScope
            scope.launch {
                val restored = progressStorage.progressFlow.first()
                _uiState.update { current ->
                    buildUiState(
                        progress = restored,
                        activePuzzle = current.activePuzzle,
                        lastCompletion = current.lastCompletion,
                        isLoaded = true
                    )
                }
            }
        }
    }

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
        activePuzzleStartTimeMs = timeProvider()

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
                elapsedSeconds = 0L,
                alreadyCompleted = alreadyCompleted,
                feedbackType = initialFeedbackType,
                feedbackMessage = initialFeedbackMessage
            ),
            lastCompletion = null,
            isLoaded = true
        )
        if (!alreadyCompleted) {
            persistProgress()
        }
        return true
    }

    /**
     * Updates elapsed solving time and auto-suggestion status while the player
     * is actively viewing a puzzle.
     */
    fun refreshElapsedTime() {
        val active = _uiState.value.activePuzzle ?: return
        val elapsed = ((timeProvider() - activePuzzleStartTimeMs) / 1000L).coerceAtLeast(0L)
        val suggestHint = !active.alreadyCompleted && HintEngine.shouldSuggestHint(
            totalHints = active.puzzle.hints.size,
            hintsAlreadyShown = active.unlockedHintCount,
            incorrectAttempts = active.incorrectAttempts,
            elapsedSeconds = elapsed
        )
        if (elapsed != active.elapsedSeconds || suggestHint != active.isHintSuggested) {
            _uiState.update { state ->
                val currentActive = state.activePuzzle ?: return@update state
                state.copy(
                    activePuzzle = currentActive.copy(
                        elapsedSeconds = elapsed,
                        isHintSuggested = suggestHint
                    )
                )
            }
        }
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

    /**
     * Evaluates a hint request via [HintEngine] so hints unlock strictly in order
     * and cannot be bypassed by rapid repeated taps.
     */
    fun requestHint() {
        refreshElapsedTime()
        _uiState.update { state ->
            val active = state.activePuzzle ?: return@update state
            val elapsed = ((timeProvider() - activePuzzleStartTimeMs) / 1000L).coerceAtLeast(0L)
            val extraAssist = state.progress.recentStruggles > 0
            val decision = HintEngine.evaluateRequest(
                totalHints = active.puzzle.hints.size,
                hintsAlreadyShown = active.unlockedHintCount,
                incorrectAttempts = active.incorrectAttempts,
                elapsedSeconds = elapsed,
                extraAssistanceMode = extraAssist
            )

            val updatedActive = when (decision) {
                is HintRequestResult.Unlocked -> active.copy(
                    unlockedHintCount = decision.newUnlockedCount,
                    elapsedSeconds = elapsed,
                    hintStatusMessage = decision.message,
                    isHintSuggested = false
                )

                is HintRequestResult.BlockedBySequence -> active.copy(
                    elapsedSeconds = elapsed,
                    hintStatusMessage = decision.reason
                )

                HintRequestResult.AllRevealed -> active.copy(
                    elapsedSeconds = elapsed,
                    hintStatusMessage = "All ${active.puzzle.hints.size} progressive hints are already visible.",
                    isHintSuggested = false
                )
            }
            state.copy(activePuzzle = updatedActive)
        }
    }

    /**
     * Validates the current answer, updates score/unlocks/adaptive difficulty on success,
     * persists progress locally, and returns true when solved.
     */
    fun submitAnswer(): Boolean {
        refreshElapsedTime()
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
                val newAttempts = active.incorrectAttempts + 1
                val elapsed = ((timeProvider() - activePuzzleStartTimeMs) / 1000L).coerceAtLeast(0L)
                val suggestHint = !active.alreadyCompleted && HintEngine.shouldSuggestHint(
                    totalHints = puzzle.hints.size,
                    hintsAlreadyShown = active.unlockedHintCount,
                    incorrectAttempts = newAttempts,
                    elapsedSeconds = elapsed
                )
                _uiState.update {
                    it.copy(
                        activePuzzle = active.copy(
                            incorrectAttempts = newAttempts,
                            elapsedSeconds = elapsed,
                            isHintSuggested = suggestHint,
                            feedbackType = AnswerFeedbackType.INCORRECT,
                            feedbackMessage = "Not quite right. Re-read the clue carefully or request a hint."
                        )
                    )
                }
                false
            }

            ValidationResult.Correct -> {
                val elapsed = ((timeProvider() - activePuzzleStartTimeMs) / 1000L).coerceAtLeast(0L)
                val evaluation = ScoringEngine.evaluate(
                    puzzle = puzzle,
                    incorrectAttempts = active.incorrectAttempts,
                    hintsUsed = active.unlockedHintCount,
                    alreadyCompleted = active.alreadyCompleted
                )

                val prevProgress = state.progress
                val updatedCompleted = prevProgress.completedPuzzleIds + puzzle.id
                val remainingUnsolved = allPuzzles.filter { it.id !in updatedCompleted }

                val difficultyAdjustment = AdaptiveDifficultyEngine.evaluateCompletion(
                    currentDifficulty = prevProgress.currentDifficulty,
                    consecutiveGoodSolves = prevProgress.consecutiveGoodSolves,
                    recentStruggles = prevProgress.recentStruggles,
                    incorrectAttempts = active.incorrectAttempts,
                    hintsUsed = active.unlockedHintCount,
                    elapsedSeconds = elapsed,
                    wasAlreadyCompleted = active.alreadyCompleted,
                    remainingUnsolvedPuzzles = remainingUnsolved
                )

                val nextInCategory = PuzzleCatalog.nextInCategory(puzzle.id)?.id
                val recommendedNext = AdaptiveDifficultyEngine.selectNextPuzzle(
                    allPuzzles = allPuzzles,
                    completedPuzzleIds = updatedCompleted,
                    unlockedPuzzleIds = prevProgress.unlockedPuzzleIds,
                    targetDifficulty = difficultyAdjustment.newDifficulty,
                    excludePuzzleId = puzzle.id
                )?.puzzle?.id

                val updatedUnlocked = buildSet {
                    addAll(prevProgress.unlockedPuzzleIds)
                    add(puzzle.id)
                    if (nextInCategory != null) add(nextInCategory)
                    if (recommendedNext != null) add(recommendedNext)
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
                    totalScore = prevProgress.totalScore + evaluation.pointsAwarded,
                    currentDifficulty = difficultyAdjustment.newDifficulty,
                    consecutiveGoodSolves = difficultyAdjustment.newConsecutiveGoodSolves,
                    recentStruggles = difficultyAdjustment.newRecentStruggles
                )

                val summary = CompletionSummary(
                    puzzle = puzzle,
                    pointsEarned = evaluation.pointsAwarded,
                    starsEarned = evaluation.starsEarned,
                    wasAlreadyCompleted = active.alreadyCompleted,
                    updatedDifficulty = difficultyAdjustment.newDifficulty,
                    difficultyFeedback = difficultyAdjustment.reasonMessage
                )

                _uiState.value = buildUiState(
                    progress = updatedProgress,
                    activePuzzle = active.copy(
                        elapsedSeconds = elapsed,
                        feedbackType = AnswerFeedbackType.CORRECT,
                        feedbackMessage = "Case cracked!"
                    ),
                    lastCompletion = summary,
                    isLoaded = true
                )
                if (updatedProgress != prevProgress) {
                    persistProgress()
                }
                true
            }
        }
    }

    /**
     * Selects the next puzzle using [AdaptiveDifficultyEngine] so difficulty adjustments
     * directly influence subsequent puzzle selection while never trapping the player.
     */
    fun findNextAvailablePuzzleId(excludePuzzleId: String? = null): String? {
        val progress = _uiState.value.progress
        val selection = AdaptiveDifficultyEngine.selectNextPuzzle(
            allPuzzles = allPuzzles,
            completedPuzzleIds = progress.completedPuzzleIds,
            unlockedPuzzleIds = progress.unlockedPuzzleIds,
            targetDifficulty = progress.currentDifficulty,
            excludePuzzleId = excludePuzzleId
        ) ?: return null

        val chosenId = selection.puzzle.id
        if (chosenId !in progress.unlockedPuzzleIds) {
            val updatedProgress = progress.copy(
                unlockedPuzzleIds = progress.unlockedPuzzleIds + chosenId
            )
            _uiState.value = buildUiState(
                progress = updatedProgress,
                activePuzzle = _uiState.value.activePuzzle,
                lastCompletion = _uiState.value.lastCompletion,
                isLoaded = true
            )
            persistProgress()
        }
        return chosenId
    }

    private fun persistProgress() {
        if (progressStorage is InMemoryProgressStorage && persistenceScope == null) {
            return
        }
        val scope = persistenceScope ?: viewModelScope
        scope.launch {
            persistMutex.withLock {
                progressStorage.saveProgress(_uiState.value.progress)
            }
        }
    }

    private fun buildUiState(
        progress: PlayerProgress,
        activePuzzle: ActivePuzzleState? = null,
        lastCompletion: CompletionSummary? = null,
        isLoaded: Boolean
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
            isLoaded = isLoaded
        )
    }

    companion object {
        fun provideFactory(context: Context): ViewModelProvider.Factory {
            val appContext = context.applicationContext
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MysteryQuestViewModel(
                        progressStorage = DataStoreProgressRepository(appContext)
                    ) as T
                }
            }
        }
    }
}
