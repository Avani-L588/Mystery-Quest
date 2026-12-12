package com.mysteryquest.app

import com.mysteryquest.app.game.hints.HintEngine
import com.mysteryquest.app.game.hints.HintRequestResult
import com.mysteryquest.app.viewmodel.MysteryQuestViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit tests for Milestone 4: rule-based progressive HintEngine and ViewModel hint sequence.
 */
class HintEngineTest {

    @Test
    fun hint1UnlocksImmediatelyAndCannotBeBypassedByRapidTaps() {
        val level1 = HintEngine.evaluateRequest(
            totalHints = 3,
            hintsAlreadyShown = 0,
            incorrectAttempts = 0,
            elapsedSeconds = 2L
        )
        assertTrue(level1 is HintRequestResult.Unlocked)
        assertEquals(1, (level1 as HintRequestResult.Unlocked).newUnlockedCount)

        // Repeated tap immediately after with 0 errors and <25s elapsed must be blocked
        val blockedLevel2 = HintEngine.evaluateRequest(
            totalHints = 3,
            hintsAlreadyShown = 1,
            incorrectAttempts = 0,
            elapsedSeconds = 5L
        )
        assertTrue(blockedLevel2 is HintRequestResult.BlockedBySequence)
    }

    @Test
    fun hint2AndHint3UnlockViaAttemptsOrTimeThresholds() {
        // Level 2 via 1 incorrect attempt
        val level2ByAttempt = HintEngine.evaluateRequest(
            totalHints = 3,
            hintsAlreadyShown = 1,
            incorrectAttempts = 1,
            elapsedSeconds = 5L
        )
        assertTrue(level2ByAttempt is HintRequestResult.Unlocked)
        assertEquals(2, (level2ByAttempt as HintRequestResult.Unlocked).newUnlockedCount)

        // Level 3 blocked with only 1 attempt and 20s
        val blockedLevel3 = HintEngine.evaluateRequest(
            totalHints = 3,
            hintsAlreadyShown = 2,
            incorrectAttempts = 1,
            elapsedSeconds = 20L
        )
        assertTrue(blockedLevel3 is HintRequestResult.BlockedBySequence)

        // Level 3 unlocked via elapsed time >= 45s
        val level3ByTime = HintEngine.evaluateRequest(
            totalHints = 3,
            hintsAlreadyShown = 2,
            incorrectAttempts = 0,
            elapsedSeconds = 45L
        )
        assertTrue(level3ByTime is HintRequestResult.Unlocked)
        assertEquals(3, (level3ByTime as HintRequestResult.Unlocked).newUnlockedCount)

        // Beyond 3 hints returns AllRevealed
        val allShown = HintEngine.evaluateRequest(
            totalHints = 3,
            hintsAlreadyShown = 3,
            incorrectAttempts = 5,
            elapsedSeconds = 90L
        )
        assertEquals(HintRequestResult.AllRevealed, allShown)
    }

    @Test
    fun viewModelEnforcesProgressiveHintsAndAutoSuggestion() {
        var fakeTimeMs = 1_000L
        val vm = MysteryQuestViewModel(timeProvider = { fakeTimeMs })

        assertTrue(vm.openCase("riddle_1"))
        assertFalse(vm.uiState.value.activePuzzle!!.isHintSuggested)

        // Request Hint 1 immediately
        vm.requestHint()
        assertEquals(1, vm.uiState.value.activePuzzle!!.unlockedHintCount)

        // Immediate second tap should NOT unlock Hint 2
        vm.requestHint()
        assertEquals(1, vm.uiState.value.activePuzzle!!.unlockedHintCount)
        assertTrue(vm.uiState.value.activePuzzle!!.hintStatusMessage.contains("Hint 2"))

        // Advance fake clock by 30 seconds -> Hint 2 unlocks and auto-suggestion also works on time
        fakeTimeMs += 30_000L
        vm.refreshElapsedTime()
        assertEquals(30L, vm.uiState.value.activePuzzle!!.elapsedSeconds)

        vm.requestHint()
        assertEquals(2, vm.uiState.value.activePuzzle!!.unlockedHintCount)

        // Submit 2 wrong answers -> Hint 3 threshold met via attempts
        vm.onAnswerInputChanged("wind")
        vm.submitAnswer()
        vm.onAnswerInputChanged("shadow")
        vm.submitAnswer()
        assertEquals(2, vm.uiState.value.activePuzzle!!.incorrectAttempts)

        vm.requestHint()
        assertEquals(3, vm.uiState.value.activePuzzle!!.unlockedHintCount)
    }
}
