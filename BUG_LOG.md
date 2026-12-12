# BUG_LOG.md — Mystery Quest Bug & Resolution Log

This file records actual issues encountered during development and how each was diagnosed, fixed, and retested.

---

## Bug #1: Vector Drawable Attribute Error in Adaptive Launcher Icon
- **Milestone:** Milestone 1 (Project Foundation)
- **File:** `app/src/main/res/drawable/ic_launcher_foreground.xml`
- **Error Description:** `:app:processDebugResources` failed during the initial Gradle build with:
  `error: attribute android:strokeCap is private. error: failed linking file resources.`
- **Root Cause:** Android Vector Drawables use `android:strokeLineCap` for stroke line cap styling, whereas `android:strokeCap` is a private/non-public attribute name.
- **Fix Implemented:** Replaced `android:strokeCap="round"` with `android:strokeLineCap="round"` on the magnifying glass handle path.
- **Retesting Result:** **PASS** — Re-ran `.\gradlew.bat assembleDebug testDebugUnitTest`, and resource linking, APK packaging, and unit tests succeeded cleanly.

---

## Bug #2: Async DataStore Assertion Race in `ProgressPersistenceTest`
- **Milestone:** Milestone 6 (Progress Persistence)
- **File:** `app/src/test/java/com/mysteryquest/app/ProgressPersistenceTest.kt`
- **Error Description:** `progressSurvivesSimulatedAppRestartUsingRealDataStore` failed at `assertTrue(session1Vm.uiState.value.isLoaded)` (`java.lang.AssertionError`).
- **Root Cause:** `PreferenceDataStoreFactory.create` performs disk I/O asynchronously on `Dispatchers.IO`, whereas the test used `runTest` with `UnconfinedTestDispatcher` and checked `isLoaded` immediately before the background I/O read finished.
- **Fix Implemented:** Updated the test to run inside `runBlocking` with an explicit `Dispatchers.IO` scope and await `session1Vm.uiState.first { it.isLoaded }` and DataStore write completion via `withTimeout(5_000L)`.
- **Retesting Result:** **PASS** — Re-ran `.\gradlew.bat assembleDebug testDebugUnitTest`; all 15/15 unit tests passed.
