package com.mysteryquest.app

import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.puzzles.PuzzleCatalog
import com.mysteryquest.app.game.difficulty.AdaptiveDifficultyEngine
import com.mysteryquest.app.viewmodel.MysteryQuestViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Milestone 5: rule-based AdaptiveDifficultyEngine and puzzle selection.
 */
class AdaptiveDifficultyTest {

    @Test
    fun strongPerformanceIncreasesDifficultyAfterThreeConsecutiveGoodSolves() {
        var difficulty = DifficultyLevel.EASY
        var streak = 0
        var struggles = 0

        repeat(3) {
            val adj = AdaptiveDifficultyEngine.evaluateCompletion(
                currentDifficulty = difficulty,
                consecutiveGoodSolves = streak,
                recentStruggles = struggles,
                incorrectAttempts = 0,
                hintsUsed = 0,
                elapsedSeconds = 15L,
                wasAlreadyCompleted = false,
                remainingUnsolvedPuzzles = PuzzleCatalog.allPuzzles
            )
            difficulty = adj.newDifficulty
            streak = adj.newConsecutiveGoodSolves
            struggles = adj.newRecentStruggles
        }

        assertEquals(DifficultyLevel.MEDIUM, difficulty)
        assertEquals(0, streak)
    }

    @Test
    fun repeatedIncorrectAnswersReduceDifficultyAndOfferMoreAssistance() {
        val adj = AdaptiveDifficultyEngine.evaluateCompletion(
            currentDifficulty = DifficultyLevel.HARD,
            consecutiveGoodSolves = 2,
            recentStruggles = 0,
            incorrectAttempts = 4,
            hintsUsed = 2,
            elapsedSeconds = 95L,
            wasAlreadyCompleted = false,
            remainingUnsolvedPuzzles = PuzzleCatalog.allPuzzles
        )

        assertEquals(DifficultyLevel.MEDIUM, adj.newDifficulty)
        assertEquals(0, adj.newConsecutiveGoodSolves)
        assertTrue(adj.offerMoreAssistance)
    }

    @Test
    fun averagePerformanceMaintainsDifficulty() {
        val adj = AdaptiveDifficultyEngine.evaluateCompletion(
            currentDifficulty = DifficultyLevel.MEDIUM,
            consecutiveGoodSolves = 1,
            recentStruggles = 0,
            incorrectAttempts = 2,
            hintsUsed = 1,
            elapsedSeconds = 40L,
            wasAlreadyCompleted = false,
            remainingUnsolvedPuzzles = PuzzleCatalog.allPuzzles
        )

        assertEquals(DifficultyLevel.MEDIUM, adj.newDifficulty)
        assertEquals(0, adj.newConsecutiveGoodSolves)
    }

    @Test
    fun selectNextPuzzleFallsBackGracefullyWhenTargetDifficultyExhausted() {
        val allHardIds = PuzzleCatalog.allPuzzles
            .filter { it.difficulty == DifficultyLevel.HARD }
            .map { it.id }
            .toSet()

        val selection = AdaptiveDifficultyEngine.selectNextPuzzle(
            allPuzzles = PuzzleCatalog.allPuzzles,
            completedPuzzleIds = allHardIds,
            unlockedPuzzleIds = PuzzleCatalog.starterUnlockedIds,
            targetDifficulty = DifficultyLevel.HARD
        )

        assertNotNull(selection)
        assertTrue(selection!!.usedFallbackDifficulty)
        assertEquals(DifficultyLevel.MEDIUM, selection.puzzle.difficulty)
        assertTrue(selection.puzzle.id !in allHardIds)

        // When all puzzles are completed, returns null cleanly
        val allIds = PuzzleCatalog.allPuzzles.map { it.id }.toSet()
        val noneLeft = AdaptiveDifficultyEngine.selectNextPuzzle(
            allPuzzles = PuzzleCatalog.allPuzzles,
            completedPuzzleIds = allIds,
            unlockedPuzzleIds = allIds,
            targetDifficulty = DifficultyLevel.EASY
        )
        assertNull(noneLeft)
    }

    @Test
    fun viewModelSteersNextPuzzleSelectionAfterDifficultyIncrease() {
        val vm = MysteryQuestViewModel(timeProvider = { 1_000L })

        // Solve 3 EASY puzzles cleanly to trigger EASY -> MEDIUM promotion
        val easyStarters = listOf(
            "riddle_1" to "echo",
            "number_1" to "42",
            "pattern_1" to "ev"
        )
        easyStarters.forEach { (id, answer) ->
            assertTrue(vm.openCase(id))
            vm.onAnswerInputChanged(answer)
            assertTrue(vm.submitAnswer())
        }

        assertEquals(DifficultyLevel.MEDIUM, vm.uiState.value.progress.currentDifficulty)

        val nextId = vm.findNextAvailablePuzzleId()
        assertNotNull(nextId)
        val nextPuzzle = PuzzleCatalog.findById(nextId!!)!!
        assertEquals(DifficultyLevel.MEDIUM, nextPuzzle.difficulty)
        assertTrue(vm.openCase(nextId))
    }
}
