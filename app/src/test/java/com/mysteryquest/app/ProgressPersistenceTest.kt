package com.mysteryquest.app

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.mysteryquest.app.data.models.DifficultyLevel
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
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Unit tests for Milestone 6: Jetpack Preferences DataStore persistence and restart restoration.
 */
class ProgressPersistenceTest {

    @get:Rule
    val tempFolder = TemporaryFolder()

    @Test
    fun serializeAndDeserializeStarsHandlesValidAndMalformedEntries() {
        val original = mapOf("riddle_1" to 3, "number_1" to 2, "pattern_1" to 1)
        val encoded = DataStoreProgressRepository.serializeStars(original)
        val decoded = DataStoreProgressRepository.deserializeStars(encoded)
        assertEquals(original, decoded)

        val malformed = DataStoreProgressRepository.deserializeStars("bad_entry,riddle_2:9,:2,number_2:abc")
        assertEquals(mapOf("riddle_2" to 3), malformed)
    }

    @Test
    fun progressSurvivesSimulatedAppRestartUsingRealDataStore() = runBlocking {
        val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val storeFile = File(tempFolder.root, "mystery_quest_test.preferences_pb")
            val dataStore = PreferenceDataStoreFactory.create(
                scope = ioScope,
                produceFile = { storeFile }
            )
            val repo = DataStoreProgressRepository(dataStore)

            // Session 1: Player solves two puzzles cleanly and unlocks next cases
            val session1Vm = MysteryQuestViewModel(
                progressStorage = repo,
                timeProvider = { 1_000L },
                persistenceScope = ioScope
            )
            val loaded1 = withTimeout(5_000L) { session1Vm.uiState.first { it.isLoaded } }
            assertTrue(loaded1.isLoaded)

            assertTrue(session1Vm.openCase("riddle_1"))
            session1Vm.onAnswerInputChanged("echo")
            assertTrue(session1Vm.submitAnswer())

            assertTrue(session1Vm.openCase("number_1"))
            session1Vm.onAnswerInputChanged("42")
            assertTrue(session1Vm.submitAnswer())

            val expectedScore = session1Vm.uiState.value.progress.totalScore
            assertEquals(200, expectedScore)

            // Wait until DataStore finishes flushing both solved cases to disk
            withTimeout(5_000L) {
                repo.progressFlow.first {
                    it.totalScore == expectedScore &&
                        it.completedPuzzleIds == setOf("riddle_1", "number_1")
                }
            }

            // Simulate reopening the app with a fresh ViewModel reading the same DataStore
            val session2Vm = MysteryQuestViewModel(
                progressStorage = repo,
                timeProvider = { 5_000L },
                persistenceScope = ioScope
            )
            val loaded2 = withTimeout(5_000L) { session2Vm.uiState.first { it.isLoaded } }

            val restored = loaded2.progress
            assertEquals(expectedScore, restored.totalScore)
            assertEquals(setOf("riddle_1", "number_1"), restored.completedPuzzleIds)
            assertEquals(3, restored.puzzleStars["riddle_1"])
            assertEquals(3, restored.puzzleStars["number_1"])
            assertTrue("riddle_2" in restored.unlockedPuzzleIds)
            assertTrue("number_2" in restored.unlockedPuzzleIds)
            assertEquals(2, restored.consecutiveGoodSolves)
            assertEquals(DifficultyLevel.EASY, restored.currentDifficulty)

            // Replaying a restored completed puzzle still awards 0 duplicate points
            assertTrue(session2Vm.openCase("riddle_1"))
            session2Vm.onAnswerInputChanged("echo")
            assertTrue(session2Vm.submitAnswer())
            assertEquals(expectedScore, session2Vm.uiState.value.progress.totalScore)
            assertEquals(expectedScore, repo.progressFlow.first().totalScore)
        } finally {
            ioScope.cancel()
        }
    }
}
