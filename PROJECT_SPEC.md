# PROJECT_SPEC.md — Mystery Quest: The Detective Puzzle Adventure

## 1. Project Overview
- **Project Name:** Mystery Quest
- **Project Type:** Native Android single-player puzzle game
- **Category:** Detective, mystery, and brain-training game
- **Target Users:** Students and casual players interested in puzzles, reasoning, and detective games
- **Primary Objective:** Deliver a polished, fully playable offline Android puzzle game with local progress tracking, progressive rule-based hints, and transparent rule-based adaptive difficulty.

---

## 2. Problem Statement
Many puzzle games provide fixed challenges without adapting to the player's performance or offering progressive assistance when a player struggles. **Mystery Quest** solves this by providing an engaging detective-style puzzle experience where players solve mysteries across three categories, receive progressive rule-based hints, improve their problem-solving skills, and progress through cases whose difficulty adapts transparently based on their performance.

---

## 3. Approved Requirements & Constraints
- Native Android application (Kotlin + Jetpack Compose + Material Design 3).
- Single-player gameplay.
- Fully offline operation (no internet permission required for core gameplay).
- No account registration or login.
- No external API, cloud database, or external AI service.
- No paid services, ads, or unnecessary hardware permissions.
- Approximately 15 predefined puzzles across 3 categories (5 per category).
- Rule-based progressive hint system (not trained AI/ML).
- Rule-based deterministic adaptive difficulty (not ML).
- Local progress persistence using Jetpack DataStore (Preferences DataStore).

---

## 4. Core Features (Approved Scope)
1. **Mystery Challenges:** 15 predefined local puzzles across 3 categories (Riddles, Number Puzzles, Pattern Recognition), displayed one at a time with answer input, submission, validation, feedback, explanation on completion, and duplicate-scoring prevention.
2. **Smart Hint System:** 3-level progressive rule-based hints considering incorrect attempts, time spent, and hints already requested, without prematurely revealing the answer or allowing sequence bypass.
3. **Adaptive Difficulty:** Deterministic rule-based engine evaluating consecutive successes, incorrect attempts, hints used, and time taken to adjust difficulty (`EASY`, `MEDIUM`, `HARD`) and select appropriate next puzzles without trapping the player.
4. **Progress Tracking:** Local persistence via DataStore surviving app close and restart (completed puzzles, total score, earned stars, unlocked cases, completed categories, and adaptive performance metrics).
5. **Mystery Map:** Interactive case-selection screen displaying cases grouped/tagged by category with visible states (`LOCKED`, `UNLOCKED`, `IN_PROGRESS`, `COMPLETED`), earned stars, and strict lock enforcement.

### Optional Features
- Subtle restrained animations (splash entrance, feedback transitions).
- Sound/visual polish only after all core MVP requirements are verified.

### Excluded Features
- Multiplayer, online leaderboards, cloud synchronization, advertisements, in-app purchases, external authentication, Room database (unless a genuine requirement emerges), external AI APIs, or unapproved extra screens.

---

## 5. Screen Specifications
1. **Splash Screen:** Detective emblem, app name ("Mystery Quest"), tagline, brief entrance animation, auto-advances smoothly to Home.
2. **Home Screen:** Title, detective visual identity, Start Mystery button, My Progress button, current score summary, short intro text.
3. **Mystery Map:** Case-selection interface showing all 15 mysteries across the 3 categories, locked/unlocked/in-progress/completed indicators, and earned stars.
4. **Puzzle Screen:** Category badge, puzzle title, difficulty indicator, puzzle question, answer input, Submit button, Request Hint button, current score, attempt counter, back navigation, and clear validation feedback (correct, incorrect, empty, invalid, already completed).
5. **Hint Interface:** Integrated progressive hint panel inside the Puzzle Screen showing unlocked clue levels (1 -> 2 -> 3) clearly without bypassing sequence.
6. **Puzzle Completion State/Screen:** Success message, points earned, stars earned, correct answer, explanation, and Continue button (next recommended puzzle or Mystery Map).
7. **Progress Screen:** Total points, total completed puzzles, total stars earned, category-wise progress, current adaptive difficulty level, and mystery completion overview.
8. **All-Cases-Finished State:** Completion summary when all 15 puzzles are solved, showing final score, total stars, summary, and option to revisit completed puzzles without awarding duplicate points.

---

## 6. Two Primary User Workflows
- **Workflow A — Play Mystery:** Home -> Start Mystery -> Mystery Map -> Open Unlocked Case -> Read & Answer Puzzle -> Submit / Request Hints -> Complete Puzzle (Score + Stars + Explanation) -> Continue to Next Recommended Case (affected by Adaptive Difficulty).
- **Workflow B — Track Progress:** Home -> My Progress -> View Total Score, Completed Puzzles, Earned Stars, Category Progress, Adaptive Difficulty, Mystery Status -> Return to Gameplay.

---

## 7. Architecture & Package Structure
Clean layered architecture under package `com.mysteryquest.app`:
- `ui/theme`: Material 3 dark detective color palette, typography, and theme (`Color.kt`, `Type.kt`, `Theme.kt`).
- `ui/components`: Reusable detective UI cards, badges, star indicators, and buttons (added incrementally in Milestone 2+).
- `ui/screens`: Screen Composables (`SplashScreen`, `HomeScreen`, `MysteryMapScreen`, `PuzzleScreen`, `PuzzleCompletionScreen`, `ProgressScreen`, `AllCasesFinishedScreen`).
- `navigation`: Compose Navigation routes and `MysteryQuestNavHost`.
- `data/models`: Immutable Kotlin data classes and enums (`Puzzle`, `PuzzleCategory`, `DifficultyLevel`, `CaseStatus`, `PlayerProgress`, `PuzzleResult`).
- `data/puzzles`: Predefined offline repository/catalog of 15 puzzles (5 Riddles, 5 Number Puzzles, 5 Pattern Recognition).
- `data/repository`: `ProgressRepository` backed by Jetpack Preferences DataStore.
- `game/hints`: Rule-based `HintEngine` managing progressive clue unlocking and attempt/time thresholds.
- `game/difficulty`: Deterministic `AdaptiveDifficultyEngine` evaluating performance and recommending the next puzzle.
- `game/scoring`: `ScoringEngine` computing points and stars (1–3 stars) while preventing duplicate scoring.
- `viewmodel`: `MysteryQuestViewModel` exposing `StateFlow` UI state to screens.

---

## 8. Data Models (Planned for Milestone 3)
- `PuzzleCategory`: `RIDDLES`, `NUMBER_PUZZLES`, `PATTERN_RECOGNITION`
- `DifficultyLevel`: `EASY`, `MEDIUM`, `HARD`
- `CaseStatus`: `LOCKED`, `UNLOCKED`, `IN_PROGRESS`, `COMPLETED`
- `Puzzle`: `id`, `caseNumber`, `title`, `category`, `difficulty`, `prompt`, `acceptedAnswers`, `hints` (3 levels), `explanation`, `basePoints`
- `PlayerProgress`: `completedPuzzleIds`, `puzzleStars`, `unlockedPuzzleIds`, `inProgressPuzzleId`, `totalScore`, `currentDifficulty`, `consecutiveGoodSolves`, `recentIncorrectStreak`

---

## 9. Puzzle Definitions (Planned for Milestone 3)
- 15 original, unambiguous detective-themed puzzles:
  - 5 Riddles (spanning Easy, Medium, Hard)
  - 5 Number Puzzles (spanning Easy, Medium, Hard)
  - 5 Pattern Recognition (spanning Easy, Medium, Hard)

---

## 10. Hint Rules (Implemented in Milestone 4)
- **Level 1 (Gentle Clue):** Unlocks on first hint request; auto-suggested when `incorrectAttempts >= 2` or `elapsedSeconds >= 30`.
- **Level 2 (Specific Direction):** Unlocks only after Level 1 is visible AND (`incorrectAttempts >= 1` OR `elapsedSeconds >= 25`). Auto-suggested at `incorrectAttempts >= 3` or `elapsedSeconds >= 50`.
- **Level 3 (Strong Clue):** Unlocks only after Level 2 is visible AND (`incorrectAttempts >= 2` OR `elapsedSeconds >= 45`), never directly revealing the final answer. Auto-suggested at `incorrectAttempts >= 4` or `elapsedSeconds >= 70`.
- Repeated rapid taps cannot skip levels; max 3 hints per puzzle.

---

## 11. Adaptive Difficulty Rules (Implemented in Milestone 5)
- **Increase Difficulty:** 3 consecutive strong solves (`incorrectAttempts <= 1`, `hintsUsed <= 1`, `elapsedSeconds <= 60`) steps `EASY -> MEDIUM -> HARD` when unsolved puzzles exist at the higher tier.
- **Decrease Difficulty:** Repeated wrong answers (`incorrectAttempts >= 3`) or consecutive struggling solves (`recentStruggles >= 2`) steps `HARD -> MEDIUM -> EASY` when an easier unsolved puzzle exists, and enables `extraAssistanceMode` in `HintEngine`.
- **Maintain Difficulty:** Average performance maintains the current difficulty and resets the consecutive-good streak.
- **Safety & Selection:** `AdaptiveDifficultyEngine.selectNextPuzzle` selects unsolved puzzles matching `targetDifficulty` first and falls back gracefully to the nearest available difficulty if a tier is exhausted. Replays never alter difficulty.

---

## 12. Storage Design (Implemented in Milestone 6)
- Jetpack Preferences DataStore (`androidx.datastore:datastore-preferences:1.1.7`, file `mystery_quest_progress`) via `DataStoreProgressRepository` storing:
  - `total_score` (Int)
  - `completed_puzzle_ids` (StringSet)
  - `unlocked_puzzle_ids` (StringSet)
  - `in_progress_puzzle_id` (String)
  - `puzzle_stars_serialized` (String, `id:stars` pairs)
  - `current_difficulty` (String)
  - `consecutive_good_solves` (Int)
  - `recent_struggles` (Int)

---

## 13. Environment & Dependencies
Detected local environment (verified 2026-12-12):
- **JDK:** OpenJDK 17.0.20.1 (`JAVA_HOME=C:\Program Files\Eclipse Adoptium\jdk-17.0.20.101-hotspot\`)
- **Android SDK:** `C:\Users\win11\AppData\Local\Android\Sdk` (Platforms: `android-36`, `android-37.0`; Build-Tools: `36.0.0`)
- **Android Studio:** Installed at `C:\Program Files\Android\Android Studio`
- **Gradle:** `9.3.1` (`gradle-9.3.1-all`)
- **AGP:** `9.1.0`
- **Kotlin:** `2.2.10` (with Compose Compiler plugin `2.2.10`)
- **Core Libraries:**
  - `androidx.core:core-ktx:1.16.0`
  - `androidx.activity:activity-compose:1.10.1`
  - `androidx.compose:compose-bom:2026.03.01` (`material3`, `ui`, `ui-graphics`, `ui-tooling-preview`, `material-icons-extended`)
  - `androidx.navigation:navigation-compose:2.9.0`
  - `androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4`
  - `androidx.datastore:datastore-preferences:1.1.7` (to be added in Milestone 6)
  - Testing: `junit:junit:4.13.2`, `org.jetbrains.kotlinx:kotlinx-coroutines-test:1.9.0`
- **Emulator/Device Status:** No AVDs currently configured in `~/.android/avd`; `adb` daemon could not connect inside sandboxed shell.

---

## 14. Development Milestones & Status
- **Milestone 1: Project Foundation** — *Implemented & Build-Verified* (project setup, Material 3 detective theme, basic navigation, debug APK built)
- **Milestone 2: UI Foundation** — *Implemented & Build-Verified* (Splash, Home, Mystery Map, Puzzle + Hint Interface, Completion, Progress, All-Cases-Finished screens, and full route navigation)
- **Milestone 3: Puzzle Engine** — *Implemented & Unit-Tested* (15 predefined puzzles across 3 categories, `AnswerValidator`, `ScoringEngine`, `MysteryQuestViewModel`, and live UI state binding)
- **Milestone 4: Smart Hints** — *Implemented & Unit-Tested* (`HintEngine` deterministic thresholds over attempts, elapsed time, and prior hints; rapid-tap bypass prevention; Detective Clue Notebook UI updates)
- **Milestone 5: Adaptive Difficulty** — *Implemented & Unit-Tested* (`AdaptiveDifficultyEngine` rule-based progression, next-puzzle selection with fallback, extra-assistance linkage to `HintEngine`, Completion screen feedback)
- **Milestone 6: Progress Persistence (DataStore)** — *Implemented & Unit-Tested* (`DataStoreProgressRepository`, `ViewModelProvider.Factory` wiring, splash load guard, and restart persistence verification)
- **Milestone 7: Final Integration, Testing & Documentation** — *Implemented & Automated-Verified; Device Launch Pending* (`EndToEndWorkflowTest`, `lintDebug`, offline check, `README.md`, `TESTING.md`, `BUG_LOG.md`, `AI_USAGE.md`, `DEMO_AND_VIVA.md`)

### Completed Features
- All 5 approved core features implemented and verified at unit/integration level:
  1. Mystery Challenges (15 puzzles across 3 categories, validation, explanations, duplicate-score prevention)
  2. Smart Hint System (3-level rule-based progressive clues)
  3. Adaptive Difficulty (deterministic increase/decrease/maintain rules + next-puzzle selection)
  4. Progress Tracking (Jetpack DataStore persistence across simulated restarts)
  5. Mystery Map (Locked, Unlocked, In-Progress, Completed states + star ratings + lock enforcement)
- Complete documentation suite (`PROJECT_SPEC.md`, `README.md`, `TESTING.md`, `BUG_LOG.md`, `AI_USAGE.md`, `DEMO_AND_VIVA.md`).

### Pending Features
- None in code scope. Physical device or Android Studio AVD launch & visual inspection remain to be run by the student (see `TESTING.md`).

### Known Bugs
- Fixed during Milestone 1: `ic_launcher_foreground.xml` used `android:strokeCap` instead of `android:strokeLineCap` (resolved and rebuilt cleanly).
- Fixed during Milestone 6: `ProgressPersistenceTest` async `Dispatchers.IO` wait (resolved and passing).
- No open critical bugs reported by compiler, Android Lint (`0 errors`), or unit/integration test suite (`16/16` passing).

### Testing Status
- Build Testing (`.\gradlew.bat assembleDebug`): **PASS** (`app-debug.apk` built cleanly after final code edits).
- Android Lint (`.\gradlew.bat lintDebug`): **PASS** (`0 errors, 16 warnings`).
- Unit & E2E Integration Testing (`.\gradlew.bat testDebugUnitTest`): **PASS** (`16/16` passed across `FoundationSmokeTest`, `PuzzleEngineTest`, `HintEngineTest`, `AdaptiveDifficultyTest`, `ProgressPersistenceTest`, `EndToEndWorkflowTest`).
- Offline Manifest & URL Scan: **PASS** (`0` permissions in `AndroidManifest.xml`, `0` external URLs in `app/src/main`).
- Device / Emulator Launch & Touch UI Testing: **NOT TESTED** (`0` attached `adb devices` and no AVD configured in `C:\Users\win11\.android\avd`).
