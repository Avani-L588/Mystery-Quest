# TESTING.md — Mystery Quest Verification Report

This report records actual verification results observed after the final edits. Nothing is marked `PASS` without being executed and observed.

---

## 1. Automated Build, Lint & Unit/Integration Test Results

| Category | Test Scenario / Command | Expected Outcome | Actual Outcome | Status |
| :--- | :--- | :--- | :--- | :--- |
| Build | `.\gradlew.bat assembleDebug` | Gradle sync, Kotlin compilation, resource linking, and APK packaging succeed | `BUILD SUCCESSFUL`; produced `app/build/outputs/apk/debug/app-debug.apk` | **PASS** |
| Lint | `.\gradlew.bat lintDebug` | Zero critical/blocking Android Lint errors | `0 errors, 16 warnings` (version/monochrome-icon notices only) | **PASS** |
| Navigation Routes | `FoundationSmokeTest.navigationRoutesAreUniqueAndNonBlank` | All 7 route constants unique and argument builders valid | 1/1 passed | **PASS** |
| Puzzle Catalog | `PuzzleEngineTest.catalogHas15PuzzlesAcross3CategoriesAndAllDifficulties` | 15 unique puzzles (5 Riddles, 5 Number Puzzles, 5 Pattern Recognition), 3 hints each, explanations, positive points | Passed | **PASS** |
| Answer Validation | `PuzzleEngineTest.answerValidatorHandlesEmptyInvalidCorrectAndIncorrect` | Empty, non-alphanumeric/non-numeric invalid, normalized correct, and incorrect answers classified accurately | Passed | **PASS** |
| Scoring & Replay | `PuzzleEngineTest.scoringEngineAwardsStarsAndPreventsDuplicatePoints` | Awards 1–3 stars and deducts penalties; replay awards 0 duplicate points | Passed | **PASS** |
| Gameplay & Unlocks | `PuzzleEngineTest.viewModelSolvesPuzzlesUnlocksNextAndPreventsDuplicateScoring` | Locked cases blocked; solving unlocks next case; all 3 categories solvable; replay awards 0 points | Passed | **PASS** |
| Hint Progression | `HintEngineTest.hint1UnlocksImmediatelyAndCannotBeBypassedByRapidTaps` | Hint 1 unlocks on request; immediate rapid tap cannot unlock Hint 2 | Passed | **PASS** |
| Hint Thresholds | `HintEngineTest.hint2AndHint3UnlockViaAttemptsOrTimeThresholds` | Hint 2 & 3 unlock via attempt/time thresholds; max 3 hints | Passed | **PASS** |
| Hint ViewModel & Timer | `HintEngineTest.viewModelEnforcesProgressiveHintsAndAutoSuggestion` | ViewModel tracks elapsed seconds, blocks premature Hint 2, and unlocks via fake clock/attempts | Passed | **PASS** |
| Adaptive Increase | `AdaptiveDifficultyTest.strongPerformanceIncreasesDifficultyAfterThreeConsecutiveGoodSolves` | 3 consecutive strong solves step `EASY -> MEDIUM` | Passed | **PASS** |
| Adaptive Decrease | `AdaptiveDifficultyTest.repeatedIncorrectAnswersReduceDifficultyAndOfferMoreAssistance` | Repeated errors step `HARD -> MEDIUM` and enable extra assistance | Passed | **PASS** |
| Adaptive Maintain | `AdaptiveDifficultyTest.averagePerformanceMaintainsDifficulty` | Average solve keeps current difficulty and resets streak | Passed | **PASS** |
| Adaptive Fallback | `AdaptiveDifficultyTest.selectNextPuzzleFallsBackGracefullyWhenTargetDifficultyExhausted` | Exhausted difficulty falls back cleanly to nearest unsolved tier; returns `null` when all solved | Passed | **PASS** |
| Adaptive Selection | `AdaptiveDifficultyTest.viewModelSteersNextPuzzleSelectionAfterDifficultyIncrease` | Promoting to `MEDIUM` causes `findNextAvailablePuzzleId` to pick a `MEDIUM` puzzle | Passed | **PASS** |
| Stars Serialization | `ProgressPersistenceTest.serializeAndDeserializeStarsHandlesValidAndMalformedEntries` | Valid map round-trips cleanly; malformed entries ignored safely | Passed | **PASS** |
| DataStore Restart | `ProgressPersistenceTest.progressSurvivesSimulatedAppRestartUsingRealDataStore` | Real `PreferenceDataStoreFactory` disk file restores score, stars, unlocks, streaks across fresh ViewModel | Passed | **PASS** |
| Full 15-Puzzle E2E | `EndToEndWorkflowTest.complete15PuzzleJourneyWithPersistenceAndReplayProtection` | Full 15-puzzle playthrough reaches `allCasesCompleted`, 5/5 in all 3 categories, persists across restart, blocks duplicate replay points | Passed | **PASS** |
| Offline Check | `AndroidManifest.xml` & source URL scan | Zero `INTERNET` permission and zero external URLs in `app/src/main` | 0 permissions, 0 external URLs | **PASS** |

**Total Automated JVM Tests:** `16 / 16` passed (`0` failures, `0` errors, `0` skipped).

---

## 2. Device / Emulator Tests (Requires Physical Phone or Android Studio AVD)

At the time of final verification, `adb devices` reported `0` attached devices and no AVDs were configured in `C:\Users\win11\.android\avd`. Therefore, live device/emulator checks remain **NOT TESTED**:

| Category | Test Scenario | Expected Outcome | Status |
| :--- | :--- | :--- | :--- |
| App Launch | Install and launch `app-debug.apk` on emulator or Android phone | Splash animates smoothly and opens Home screen without crash | **NOT TESTED** |
| Touch Navigation | Navigate Home -> Mystery Map -> Puzzle -> Completion -> Progress -> All Finished | All buttons, back arrows, category filter chips, and snackbars respond smoothly | **NOT TESTED** |
| Visual Layout | Inspect typography, card spacing, locked vs unlocked states across screen sizes | No clipping, overlapping text, or unreadable contrast | **NOT TESTED** |
| Process Kill Restart | Solve a puzzle, force-stop/swipe app from recents, and relaunch on device | Score, stars, and unlocked cases remain restored from DataStore | **NOT TESTED** |
