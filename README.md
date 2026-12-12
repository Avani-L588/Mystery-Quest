# Mystery Quest — The Detective Puzzle Adventure

**Mystery Quest** is an offline, single-player native Android detective puzzle game built with **Kotlin**, **Jetpack Compose**, and **Material Design 3**.

---

## Problem Statement
Many puzzle games give players static challenges without adapting to how well they are doing or offering gradual clues when they get stuck. Mystery Quest provides an engaging detective mystery experience across three puzzle categories with:
- **Progressive rule-based hints** that help step-by-step without giving away the answer.
- **Transparent rule-based adaptive difficulty** that scales challenges up or down based on accuracy, hint usage, and time.
- **Local offline progress persistence** so every solved case, star, and point survives closing and reopening the app.

---

## Features Implemented
1. **15 Offline Mystery Challenges (3 Categories × 5 Puzzles):**
   - **Riddles** (logical deduction)
   - **Number Puzzles** (sequences and mathematical reasoning)
   - **Pattern Recognition** (letter, cipher, and sequence patterns)
   - Includes empty, invalid, incorrect, and already-completed input feedback plus post-solve explanations and duplicate-score protection.
2. **Smart Hint System (Rule-Based):**
   - 3 progressive clue levels (Gentle -> Specific -> Strong) gated by deterministic rules over wrong attempts, elapsed time, and prior hints shown—preventing rapid-tap skipping.
3. **Adaptive Difficulty Engine (Rule-Based):**
   - Promotes difficulty (`EASY -> MEDIUM -> HARD`) after 3 consecutive strong solves, steps down (`HARD -> MEDIUM -> EASY`) on repeated struggles when easier puzzles exist, enables faster clue assistance after struggles, and steers next-puzzle selection with safe fallbacks.
4. **Interactive Mystery Map:**
   - Displays all 15 cases with category filters and distinct **Locked**, **Unlocked**, **In Progress**, and **Completed** states plus earned stars (`0–3 ★`). Locked cases block access with a snackbar explanation.
5. **Local Progress Persistence (Jetpack DataStore):**
   - Saves total score, completed puzzles, unlocked puzzles, per-case stars, active case, and adaptive difficulty metrics offline in `mystery_quest_progress.preferences_pb`.
6. **Complete 8-Screen Detective Flow:**
   - Splash Screen, Home Screen, Mystery Map, Puzzle Screen, Progressive Hint Notebook, Puzzle Completion Screen, Progress Screen, and All-Cases-Finished Summary Screen.

---

## Technology Stack
- **Language:** Kotlin (`2.2.10`)
- **UI Toolkit:** Jetpack Compose + Material Design 3 (`Compose BOM 2026.03.01`)
- **Architecture:** Layered UI + Game Engines (`game/hints`, `game/difficulty`, `game/scoring`) + Data (`data/puzzles`, `data/repository`) + `MysteryQuestViewModel` (`StateFlow`)
- **Navigation:** Navigation Compose (`2.9.0`)
- **Local Storage:** Jetpack Preferences DataStore (`1.1.7`)
- **Build System:** Gradle `9.3.1`, Android Gradle Plugin `9.1.0`, `minSdk = 26`, `compileSdk = 36`, `targetSdk = 36`
- **Testing:** JUnit 4 + `kotlinx-coroutines-test` + Android Lint

---

## Offline Functionality & Privacy
- Requires **zero internet connection** (`AndroidManifest.xml` declares no `INTERNET` or hardware permissions).
- Uses no external APIs, cloud databases, login accounts, advertisements, or external image URLs.
- All 15 puzzles, vector graphics, Canvas backgrounds, game logic, and DataStore persistence run 100% locally on the device.

---

## Installation & Execution Instructions

### Option A: Run in Android Studio (Recommended)
1. Open **Android Studio** and select **Open** -> choose `D:\Mystery_Quest`.
2. Wait for Gradle Sync to finish.
3. Create or start an Android Emulator (**Device Manager -> Create Virtual Device**, API 26+) or connect an Android phone with **USB Debugging** enabled.
4. Click **Run (`▶`)** to install and launch **Mystery Quest**.

### Option B: Build & Test via Command Line (Windows PowerShell)
```powershell
# Build the debug APK
.\gradlew.bat assembleDebug

# Run all 16 automated unit and end-to-end integration tests
.\gradlew.bat testDebugUnitTest

# Run Android Lint checks
.\gradlew.bat lintDebug
```
The compiled debug APK is generated at:
`app\build\outputs\apk\debug\app-debug.apk`

---

## Project Documentation
- [PROJECT_SPEC.md](file:///D:/Mystery_Quest/PROJECT_SPEC.md) — Architecture, rules, models, and milestone tracker
- [TESTING.md](file:///D:/Mystery_Quest/TESTING.md) — Automated test/lint results and device test checklist
- [BUG_LOG.md](file:///D:/Mystery_Quest/BUG_LOG.md) — Bugs encountered and verified fixes
- [AI_USAGE.md](file:///D:/Mystery_Quest/AI_USAGE.md) — Transparent summary of AI assistance and learning concepts
- [DEMO_AND_VIVA.md](file:///D:/Mystery_Quest/DEMO_AND_VIVA.md) — 3–5 minute demo script and 16 viva Q&As

---

## Known Limitations
- **No screenshots or live device run recorded yet:** No Android Virtual Device (AVD) or physical USB device was attached in the CLI environment during development, so interactive touch/UI testing on a real screen remains to be executed in Android Studio (see `TESTING.md`).
- **Fixed offline catalog:** Includes 15 predefined text/number puzzles; adding more puzzles requires updating `PuzzleCatalog.kt`.
- **Rule-based engines:** Hints and adaptive difficulty are deterministic rule-based algorithms, not trained machine-learning models.
