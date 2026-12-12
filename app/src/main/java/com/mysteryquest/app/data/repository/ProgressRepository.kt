package com.mysteryquest.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.PlayerProgress
import com.mysteryquest.app.data.puzzles.PuzzleCatalog
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.mysteryQuestDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mystery_quest_progress"
)

/**
 * Abstraction for saving and restoring player progress locally.
 */
interface ProgressStorage {
    val progressFlow: Flow<PlayerProgress>
    suspend fun saveProgress(progress: PlayerProgress)
}

/**
 * Lightweight in-memory storage used for fast deterministic unit tests.
 */
class InMemoryProgressStorage(
    val initialProgress: PlayerProgress = PlayerProgress(
        unlockedPuzzleIds = PuzzleCatalog.starterUnlockedIds
    )
) : ProgressStorage {
    private val state = MutableStateFlow(initialProgress)
    override val progressFlow: Flow<PlayerProgress> = state.asStateFlow()

    override suspend fun saveProgress(progress: PlayerProgress) {
        state.value = progress
    }
}

/**
 * Jetpack Preferences DataStore implementation that persists player progress
 * offline on the Android device across app restarts.
 */
class DataStoreProgressRepository(
    private val dataStore: DataStore<Preferences>
) : ProgressStorage {

    constructor(context: Context) : this(context.applicationContext.mysteryQuestDataStore)

    private object Keys {
        val COMPLETED_PUZZLES = stringSetPreferencesKey("completed_puzzle_ids")
        val UNLOCKED_PUZZLES = stringSetPreferencesKey("unlocked_puzzle_ids")
        val IN_PROGRESS_PUZZLE = stringPreferencesKey("in_progress_puzzle_id")
        val PUZZLE_STARS = stringPreferencesKey("puzzle_stars_serialized")
        val TOTAL_SCORE = intPreferencesKey("total_score")
        val CURRENT_DIFFICULTY = stringPreferencesKey("current_difficulty")
        val CONSECUTIVE_GOOD_SOLVES = intPreferencesKey("consecutive_good_solves")
        val RECENT_STRUGGLES = intPreferencesKey("recent_struggles")
    }

    override val progressFlow: Flow<PlayerProgress> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs ->
            val completed = prefs[Keys.COMPLETED_PUZZLES] ?: emptySet()
            val storedUnlocked = prefs[Keys.UNLOCKED_PUZZLES] ?: emptySet()
            val unlocked = buildSet {
                addAll(PuzzleCatalog.starterUnlockedIds)
                addAll(storedUnlocked)
                addAll(completed)
            }
            val inProgress = prefs[Keys.IN_PROGRESS_PUZZLE]?.takeIf { it.isNotBlank() }
            val stars = deserializeStars(prefs[Keys.PUZZLE_STARS].orEmpty())
            val score = (prefs[Keys.TOTAL_SCORE] ?: 0).coerceAtLeast(0)
            val difficultyName = prefs[Keys.CURRENT_DIFFICULTY]
            val difficulty = DifficultyLevel.entries.firstOrNull { it.name == difficultyName }
                ?: DifficultyLevel.EASY
            val consecutiveGood = (prefs[Keys.CONSECUTIVE_GOOD_SOLVES] ?: 0).coerceAtLeast(0)
            val recentStruggles = (prefs[Keys.RECENT_STRUGGLES] ?: 0).coerceAtLeast(0)

            PlayerProgress(
                completedPuzzleIds = completed,
                puzzleStars = stars,
                unlockedPuzzleIds = unlocked,
                inProgressPuzzleId = inProgress,
                totalScore = score,
                currentDifficulty = difficulty,
                consecutiveGoodSolves = consecutiveGood,
                recentStruggles = recentStruggles
            )
        }

    override suspend fun saveProgress(progress: PlayerProgress) {
        dataStore.edit { prefs ->
            prefs[Keys.COMPLETED_PUZZLES] = progress.completedPuzzleIds
            prefs[Keys.UNLOCKED_PUZZLES] = progress.unlockedPuzzleIds + PuzzleCatalog.starterUnlockedIds
            if (progress.inProgressPuzzleId != null) {
                prefs[Keys.IN_PROGRESS_PUZZLE] = progress.inProgressPuzzleId
            } else {
                prefs.remove(Keys.IN_PROGRESS_PUZZLE)
            }
            prefs[Keys.PUZZLE_STARS] = serializeStars(progress.puzzleStars)
            prefs[Keys.TOTAL_SCORE] = progress.totalScore
            prefs[Keys.CURRENT_DIFFICULTY] = progress.currentDifficulty.name
            prefs[Keys.CONSECUTIVE_GOOD_SOLVES] = progress.consecutiveGoodSolves
            prefs[Keys.RECENT_STRUGGLES] = progress.recentStruggles
        }
    }

    internal companion object {
        fun serializeStars(stars: Map<String, Int>): String {
            return stars.entries
                .sortedBy { it.key }
                .joinToString(separator = ",") { (id, count) ->
                    "$id:${count.coerceIn(1, 3)}"
                }
        }

        fun deserializeStars(raw: String): Map<String, Int> {
            if (raw.isBlank()) return emptyMap()
            val result = mutableMapOf<String, Int>()
            raw.split(",").forEach { entry ->
                val parts = entry.split(":")
                if (parts.size == 2) {
                    val id = parts[0].trim()
                    val stars = parts[1].trim().toIntOrNull()?.coerceIn(1, 3)
                    if (id.isNotEmpty() && stars != null) {
                        result[id] = stars
                    }
                }
            }
            return result
        }
    }
}
