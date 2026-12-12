package com.mysteryquest.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.mysteryquest.app.data.models.AnswerFeedbackType
import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.data.puzzles.PuzzleCatalog
import com.mysteryquest.app.data.repository.DataStoreProgressRepository
import com.mysteryquest.app.viewmodel.MysteryQuestViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * End-to-end integration test verifying Workflow A (Play Mystery), Workflow B (Track Progress),
 * All-Cases-Finished state, replay duplicate-score prevention, and DataStore persistence.
 */
class EndToEndWorkflowTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun complete15PuzzleJourneyWithPersistenceAndReplayProtection() = runBlocking {
        val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val storeFile = File(tempFolder.root, "e2e_progress.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(
                scope = ioScope,
                produceFile = { storeFile }
            )
            val repo = DataStoreProgressRepository(dataStore)

            var fakeTimeMs = 1_000L
            val vm = MysteryQuestViewModel(
                progressStorage = repo,
                timeProvider = { fakeTimeMs },
                persistenceScope = ioScope
            )
            withTimeout(5_000L) { vm.uiState.first { it.isLoaded } }

            // Initial state: 3 unlocked starters (1 per category), 12 locked
            assertEquals(3, vm.uiState.value.unlockedCount)
            assertEquals(12, vm.uiState.value.lockedCount)
            assertFalse(vm.openCase("riddle_5"))

            // Verify IN_PROGRESS status when opening a case
            assertTrue(vm.openCase("riddle_1"))
            assertEquals(
                CaseStatus.IN_PROGRESS,
                vm.uiState.value.cases.first { it.puzzle.id == "riddle_1" }.status
            )

            // Verify invalid/empty/incorrect handling before solving Case #1
            vm.onAnswerInputChanged("")
            assertFalse(vm.submitAnswer())
            assertEquals(AnswerFeedbackType.EMPTY, vm.uiState.value.activePuzzle?.feedbackType)

            vm.onAnswerInputChanged("???")
            assertFalse(vm.submitAnswer())
            assertEquals(AnswerFeedbackType.INVALID, vm.uiState.value.activePuzzle?.feedbackType)

            // Solve all 15 puzzles following adaptive recommendations
            var currentId: String? = "riddle_1"
            var solvedCount = 0
            while (currentId != null) {
                if (vm.uiState.value.activePuzzle?.puzzle?.id != currentId) {
                    assertTrue("Expected $currentId to be openable", vm.openCase(currentId))
                }
                val puzzle = PuzzleCatalog.findById(currentId)!!
                val answer = puzzle.acceptedAnswers.first()
                vm.onAnswerInputChanged(answer)
                assertTrue("Failed submitting valid answer for $currentId", vm.submitAnswer())
                solvedCount++
                fakeTimeMs += 5_000L
                currentId = vm.findNextAvailablePuzzleId(excludePuzzleId = currentId)
            }

            assertEquals(15, solvedCount)
            assertTrue(vm.uiState.value.allCasesCompleted)
            assertEquals(15, vm.uiState.value.completedCount)
            assertEquals(0, vm.uiState.value.lockedCount)
            assertEquals(DifficultyLevel.HARD, vm.uiState.value.progress.currentDifficulty)
            assertNull(vm.findNextAvailablePuzzleId())

            // Verify every category shows 5/5 completed
            vm.uiState.value.categoryProgress.forEach { catProgress ->
                assertEquals(5, catProgress.completedCount)
                assertEquals(5, catProgress.totalCount)
            }
            assertEquals(PuzzleCategory.entries.size, vm.uiState.value.categoryProgress.size)

            val finalScore = vm.uiState.value.progress.totalScore
            assertTrue(finalScore > 0)

            // Wait for DataStore disk flush, then simulate app restart
            withTimeout(5_000L) {
                repo.progressFlow.first { it.completedPuzzleIds.size == 15 && it.totalScore == finalScore }
            }

            val restartedVm = MysteryQuestViewModel(
                progressStorage = repo,
                timeProvider = { fakeTimeMs },
                persistenceScope = ioScope
            )
            val restoredState = withTimeout(5_000L) { restartedVm.uiState.first { it.isLoaded } }

            assertTrue(restoredState.allCasesCompleted)
            assertEquals(finalScore, restoredState.progress.totalScore)
            assertEquals(15, restoredState.completedCount)

            // Revisit completed puzzle after restart -> zero duplicate points
            assertTrue(restartedVm.openCase("number_3"))
            assertEquals(
                AnswerFeedbackType.ALREADY_COMPLETED,
                restartedVm.uiState.value.activePuzzle?.feedbackType
            )
            restartedVm.onAnswerInputChanged("21")
            assertTrue(restartedVm.submitAnswer())
            assertEquals(0, restartedVm.uiState.value.lastCompletion?.pointsEarned)
            assertEquals(finalScore, restartedVm.uiState.value.progress.totalScore)
        } finally {
            ioScope.cancel()
        }
    }
}
