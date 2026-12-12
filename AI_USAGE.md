# AI_USAGE.md — Transparent Record of AI Assistance & Verification

## 1. AI Tools Used
- **Antigravity CLI Coding Assistant** (following `Mystery_Quest_Master_Prompt.md` in interactive mentor mode).

## 2. Development Tasks Assisted by AI
- Inspected the Windows Android SDK, JDK 17, Gradle 9.3.1, and cached AGP/Compose dependencies.
- Created `PROJECT_SPEC.md` and incremental Git checkpoints across Milestones 1–7.
- Scaffolded the native Kotlin + Jetpack Compose + Material 3 Gradle project (`com.mysteryquest.app`).
- Implemented the 8 detective UI screens and reusable Canvas/Compose components.
- Authored the 15 offline puzzles (`PuzzleCatalog.kt`), `AnswerValidator.kt`, `ScoringEngine.kt`, rule-based `HintEngine.kt`, deterministic `AdaptiveDifficultyEngine.kt`, `DataStoreProgressRepository.kt`, and `MysteryQuestViewModel.kt`.
- Authored JVM unit and end-to-end workflow tests (`FoundationSmokeTest`, `PuzzleEngineTest`, `HintEngineTest`, `AdaptiveDifficultyTest`, `ProgressPersistenceTest`, `EndToEndWorkflowTest`).
- Authored project documentation (`README.md`, `TESTING.md`, `BUG_LOG.md`, `AI_USAGE.md`, `DEMO_AND_VIVA.md`).

## 3. Important Technical Decisions & Fixes
- Configured AGP `9.1.0` with Kotlin `2.2.10` (`org.jetbrains.kotlin.plugin.compose`) and `compileSdk = 36` matching the local SDK.
- Fixed `android:strokeLineCap` in `ic_launcher_foreground.xml`.
- Built `ProgressStorage` abstraction so production runs on real `DataStoreProgressRepository` while unit tests verify both `InMemoryProgressStorage` and real disk-backed `PreferenceDataStoreFactory`.
- Injected `timeProvider` into `MysteryQuestViewModel` so hint and adaptive difficulty time thresholds can be tested deterministically.

## 4. Student Contributions & Interactive Progression
- Provided the approved project specification and requirements (`Mystery_Quest_Master_Prompt.md`).
- Guided incremental milestone-by-milestone progression across Milestones 1 through 7.
- Reviewed milestone walkthroughs and practice exercises after each phase.

## 5. Verification Status (Honest Summary)
- **Automated Verification Completed:** Gradle debug APK compilation, Android Lint, and JVM unit/integration tests covering puzzle catalog invariants, answer validation, scoring, progressive hints, adaptive difficulty, DataStore persistence across simulated restarts, and the full 15-puzzle workflow.
- **Pending Manual Verification by Student:** Installing and launching `app-debug.apk` on an Android Emulator or physical Android device in Android Studio, visually inspecting screen layouts across device sizes, and verifying live touch navigation and real app process kill/relaunch.

## 6. Key Concepts Covered
- Jetpack Compose `@Composable` functions and declarative UI
- Material Design 3 dark theming (`ColorScheme`, `Typography`)
- Compose Navigation routes and back-stack management (`popUpTo`)
- `ViewModel` + `StateFlow` unidirectional data flow
- Rule-based (non-ML) progressive hint and adaptive difficulty logic
- Asynchronous local key-value persistence with Jetpack Preferences DataStore
