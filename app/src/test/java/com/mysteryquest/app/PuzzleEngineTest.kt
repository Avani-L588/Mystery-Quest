package com.mysteryquest.app

import com.mysteryquest.app.data.models.AnswerFeedbackType
import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.data.puzzles.PuzzleCatalog
import com.mysteryquest.app.game.scoring.AnswerValidator
import com.mysteryquest.app.game.scoring.ScoringEngine
import com.mysteryquest.app.game.scoring.ValidationResult
import com.mysteryquest.app.viewmodel.MysteryQuestViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Milestone 3: 15-puzzle catalog, AnswerValidator, ScoringEngine, and ViewModel gameplay.
 */
class PuzzleEngineTest {

    @Test
    fun catalogHas15PuzzlesAcross3CategoriesAndAllDifficulties() {
        val puzzles = PuzzleCatalog.allPuzzles
        assertEquals(15, puzzles.size)
        assertEquals(15, puzzles.map { it.id }.toSet().size)
        assertEquals(15, puzzles.map { it.caseNumber }.toSet().size)

        PuzzleCategory.entries.forEach { category ->
            val catPuzzles = PuzzleCatalog.puzzlesForCategory(category)
            assertEquals("Expected 5 puzzles in $category", 5, catPuzzles.size)
        }

        DifficultyLevel.entries.forEach { level ->
            assertTrue("Expected puzzles at difficulty $level", puzzles.any { it.difficulty == level })
        }

        puzzles.forEach { puzzle ->
            assertEquals("Puzzle ${puzzle.id} must have 3 progressive hints", 3, puzzle.hints.size)
            assertTrue(puzzle.acceptedAnswers.isNotEmpty())
            assertTrue(puzzle.explanation.isNotBlank())
            assertTrue(puzzle.basePoints > 0)
        }
    }

    @Test
    fun answerValidatorHandlesEmptyInvalidCorrectAndIncorrect() {
        val riddle = PuzzleCatalog.findById("riddle_1")!!
        val numberPuzzle = PuzzleCatalog.findById("number_1")!!
        val patternPuzzle = PuzzleCatalog.findById("pattern_1")!!

        assertEquals(ValidationResult.Empty, AnswerValidator.validate(riddle, "   "))
        assertTrue(AnswerValidator.validate(riddle, "???") is ValidationResult.Invalid)
        assertEquals(ValidationResult.Correct, AnswerValidator.validate(riddle, "  An Echo! "))
        assertEquals(ValidationResult.Incorrect, AnswerValidator.validate(riddle, "shadow"))

        assertTrue(AnswerValidator.validate(numberPuzzle, "forty two") is ValidationResult.Invalid)
        assertEquals(ValidationResult.Correct, AnswerValidator.validate(numberPuzzle, "42"))
        assertEquals(ValidationResult.Incorrect, AnswerValidator.validate(numberPuzzle, "40"))

        assertEquals(ValidationResult.Correct, AnswerValidator.validate(patternPuzzle, "EV"))
        assertEquals(ValidationResult.Incorrect, AnswerValidator.validate(patternPuzzle, "EU"))
    }

    @Test
    fun scoringEngineAwardsStarsAndPreventsDuplicatePoints() {
        val puzzle = PuzzleCatalog.findById("riddle_3")!! // 150 pts

        val perfect = ScoringEngine.evaluate(puzzle, incorrectAttempts = 0, hintsUsed = 0, alreadyCompleted = false)
        assertEquals(150, perfect.pointsAwarded)
        assertEquals(3, perfect.starsEarned)

        val goodWithHint = ScoringEngine.evaluate(puzzle, incorrectAttempts = 1, hintsUsed = 1, alreadyCompleted = false)
        assertEquals(125, goodWithHint.pointsAwarded)
        assertEquals(2, goodWithHint.starsEarned)

        val struggled = ScoringEngine.evaluate(puzzle, incorrectAttempts = 5, hintsUsed = 3, alreadyCompleted = false)
        assertEquals(60, struggled.pointsAwarded) // 40% minimum floor of 150
        assertEquals(1, struggled.starsEarned)

        val replay = ScoringEngine.evaluate(puzzle, incorrectAttempts = 0, hintsUsed = 0, alreadyCompleted = true)
        assertEquals(0, replay.pointsAwarded)
    }

    @Test
    fun viewModelSolvesPuzzlesUnlocksNextAndPreventsDuplicateScoring() {
        val vm = MysteryQuestViewModel()

        // Locked case cannot be opened
        assertFalse(vm.openCase("riddle_2"))

        // Open and solve starter riddle
        assertTrue(vm.openCase("riddle_1"))
        vm.onAnswerInputChanged("")
        assertFalse(vm.submitAnswer())
        assertEquals(AnswerFeedbackType.EMPTY, vm.uiState.value.activePuzzle?.feedbackType)

        vm.onAnswerInputChanged("wrong")
        assertFalse(vm.submitAnswer())
        assertEquals(AnswerFeedbackType.INCORRECT, vm.uiState.value.activePuzzle?.feedbackType)
        assertEquals(1, vm.uiState.value.activePuzzle?.incorrectAttempts)

        vm.onAnswerInputChanged("echo")
        assertTrue(vm.submitAnswer())

        val scoreAfterFirstSolve = vm.uiState.value.progress.totalScore
        assertEquals(90, scoreAfterFirstSolve)
        assertTrue("riddle_1" in vm.uiState.value.progress.completedPuzzleIds)
        assertTrue("riddle_2" in vm.uiState.value.progress.unlockedPuzzleIds)

        // Replay completed puzzle: should NOT award duplicate points
        assertTrue(vm.openCase("riddle_1"))
        assertEquals(AnswerFeedbackType.ALREADY_COMPLETED, vm.uiState.value.activePuzzle?.feedbackType)
        vm.onAnswerInputChanged("echo")
        assertTrue(vm.submitAnswer())
        assertEquals(scoreAfterFirstSolve, vm.uiState.value.progress.totalScore)
        assertEquals(0, vm.uiState.value.lastCompletion?.pointsEarned)

        // Solve a Number Puzzle and Pattern Puzzle too
        assertTrue(vm.openCase("number_1"))
        vm.onAnswerInputChanged("42")
        assertTrue(vm.submitAnswer())

        assertTrue(vm.openCase("pattern_1"))
        vm.onAnswerInputChanged("EV")
        assertTrue(vm.submitAnswer())

        assertEquals(3, vm.uiState.value.completedCount)
        assertEquals(CaseStatus.COMPLETED, vm.uiState.value.cases.first { it.puzzle.id == "pattern_1" }.status)
        assertNotNull(vm.findNextAvailablePuzzleId())
    }
}
