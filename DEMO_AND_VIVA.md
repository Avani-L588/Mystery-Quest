# DEMO_AND_VIVA.md — 3–5 Minute Demonstration Script & Viva Q&A

## Part 1: 3–5 Minute Live Demonstration Sequence

1. **Introduce Mystery Quest (~20s):** State that Mystery Quest is an offline native Android detective puzzle game built in Kotlin and Jetpack Compose with Material Design 3.
2. **Explain the Problem & Objective (~20s):** Traditional puzzle apps give static puzzles with no adaptive challenge or progressive help. Mystery Quest adapts difficulty and unlocks progressive rule-based hints locally with zero internet or login.
3. **Launch the App & Show Splash + Home (~25s):** Show the Splash screen animation transitioning to the Home screen displaying current score, solved cases, and stars.
4. **Open the Mystery Map (~25s):** Tap **Start Mystery**, show the 3 categories (Riddles, Number Puzzles, Pattern Recognition), demonstrate tapping a locked case (blocked with explanation snackbar), and open an unlocked case.
5. **Solve a Number Puzzle + Wrong Answer + Progressive Hints (~60s):**
   - Submit an empty or wrong answer to demonstrate validation feedback without revealing the answer.
   - Tap **Hint** for Level 1 (gentle clue), try tapping again immediately to show sequence protection, then after an incorrect attempt or wait unlock Level 2 (specific direction) and Level 3 (strong clue).
   - Submit the correct answer (`42` for Case #6).
6. **Completion Screen, Scoring & Adaptive Difficulty (~30s):** Show points awarded, stars earned, solution explanation, and the **Adaptive Difficulty** card explaining why difficulty remained or stepped up/down.
7. **Track Progress (~25s):** Return to Home -> **My Progress**, showing total points, solved count, earned stars, category progress bars, and current adaptive difficulty.
8. **Persistence Across Restart (~25s):** Close/swipe away the app completely, reopen it, and show that the saved score, stars, and unlocked cases remain intact via DataStore.

---

## Part 2: Viva Questions & Beginner-Friendly Answers

1. **What problem does Mystery Quest solve?**
   It helps casual players and students practice logical and numerical reasoning offline through detective mysteries that provide gradual hints when stuck and adjust challenge difficulty based on performance.

2. **Why was Kotlin selected?**
   Kotlin is Google's primary language for Android development. It is concise, null-safe (preventing common crashes), works seamlessly with Jetpack Compose and Coroutines, and makes immutable data classes easy to write.

3. **What is Jetpack Compose?**
   Jetpack Compose is Android's modern toolkit for building native UIs directly in Kotlin code instead of separate XML layout files. When application state changes, Compose automatically updates only the affected UI elements.

4. **What is a Composable?**
   A `@Composable` is a Kotlin function marked with the `@Composable` annotation that describes a piece of UI (like a button, card, or entire screen). Examples in our app include `HomeScreen`, `MysteryMapScreen`, and `StarRow`.

5. **How are puzzles represented in the application?**
   Each puzzle is stored locally in `PuzzleCatalog.kt` as an immutable `Puzzle` data class containing `id`, `caseNumber`, `title`, `category`, `difficulty`, `prompt`, `acceptedAnswers`, 3 `hints`, `explanation`, and `basePoints`.

6. **How does answer validation work?**
   `AnswerValidator.kt` trims spaces, checks for empty or symbol-only input, validates whole integers for Number Puzzles, normalizes case and leading articles (`a`, `an`, `the`) for text answers, and returns `Empty`, `Invalid`, `Correct`, or `Incorrect` without leaking the answer.

7. **How does the hint system work?**
   `HintEngine.kt` enforces a strict 3-level sequence (Gentle -> Specific -> Strong). Hint 1 unlocks on request; Hint 2 requires Hint 1 plus at least 1 wrong attempt or 25 seconds (15s in assisted mode); Hint 3 requires Hint 2 plus 2 wrong attempts or 45 seconds (30s in assisted mode). Rapid tapping cannot skip levels.

8. **Is the hint system real AI?**
   No. Both the Smart Hint System and Adaptive Difficulty use transparent, deterministic **rule-based logic** (`if`/`when` thresholds) on predefined local clues—there is no trained machine-learning model or external AI API.

9. **How does adaptive difficulty work?**
   `AdaptiveDifficultyEngine.kt` checks attempts, hints used, and solving time on each new completion. Three consecutive strong solves (`<= 1` error, `<= 1` hint, `<= 60s`) increase difficulty (`EASY -> MEDIUM -> HARD`). Repeated errors (`>= 3` wrong attempts or consecutive struggles) reduce difficulty (`HARD -> MEDIUM -> EASY`) when an easier unsolved case exists. `selectNextPuzzle` uses the updated difficulty to pick the next recommended puzzle with safe fallbacks.

10. **How is player progress saved?**
    `DataStoreProgressRepository.kt` saves `completedPuzzleIds`, `unlockedPuzzleIds`, `inProgressPuzzleId`, `puzzleStars`, `totalScore`, `currentDifficulty`, `consecutiveGoodSolves`, and `recentStruggles` locally in `mystery_quest_progress.preferences_pb`.

11. **Why is DataStore used?**
    Jetpack Preferences DataStore stores lightweight key-value progress asynchronously with Kotlin Coroutines and `Flow`, avoiding main-thread blocking and avoiding the boilerplate of a full SQL Room database since we only have 15 fixed puzzles.

12. **How does the Mystery Map identify locked cases?**
    Each `MysteryCaseItem` gets its `CaseStatus` in `MysteryQuestViewModel.buildUiState`: `COMPLETED` if in `completedPuzzleIds`, `IN_PROGRESS` if matching `inProgressPuzzleId`, `UNLOCKED` if in `unlockedPuzzleIds`, and `LOCKED` otherwise. Tapping a `LOCKED` card shows a snackbar notice and blocks navigation.

13. **How does the application work offline?**
    All 15 puzzles, vector graphics, Canvas backgrounds, game logic engines, and DataStore persistence live completely on-device. `AndroidManifest.xml` declares zero `INTERNET` or network permissions.

14. **How was the application tested?**
    It was verified with Gradle debug builds (`assembleDebug`), Android Lint (`lintDebug`), and automated JUnit unit/integration tests covering all 15 puzzles, validation, scoring, duplicate-score prevention, hint thresholds, adaptive difficulty, and DataStore restart restoration (with device/emulator UI testing documented honestly as pending physical/AVD execution).

15. **What are the current limitations?**
    The game has 15 predefined puzzles, answers are text/number entry rather than interactive drawing puzzles, and visual execution on a physical device or emulator still needs to be run by the user in Android Studio.

16. **What improvements could be made in a future version?**
    Add more mystery chapters, optional local sound effects, custom case-note scratchpad on the Puzzle screen, and Compose UI instrumented tests (`androidTest`) on an emulator.
