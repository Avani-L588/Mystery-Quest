package com.mysteryquest.app.data.models

/**
 * The three approved puzzle categories in Mystery Quest.
 */
enum class PuzzleCategory(val displayName: String) {
    RIDDLES("Riddles"),
    NUMBER_PUZZLES("Number Puzzles"),
    PATTERN_RECOGNITION("Pattern Recognition")
}

/**
 * Rule-based difficulty tiers used by the adaptive difficulty system.
 */
enum class DifficultyLevel(val displayName: String) {
    EASY("Easy"),
    MEDIUM("Medium"),
    HARD("Hard")
}

/**
 * Visible state of each mystery case on the Mystery Map.
 */
enum class CaseStatus(val label: String) {
    LOCKED("Locked"),
    UNLOCKED("Unlocked"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed")
}

/**
 * Immutable definition of a single offline mystery puzzle.
 */
data class Puzzle(
    val id: String,
    val caseNumber: Int,
    val title: String,
    val category: PuzzleCategory,
    val difficulty: DifficultyLevel,
    val prompt: String,
    val acceptedAnswers: List<String>,
    val hints: List<String>,
    val explanation: String,
    val basePoints: Int
)

/**
 * UI representation of a case card on the Mystery Map.
 */
data class MysteryCaseItem(
    val puzzle: Puzzle,
    val status: CaseStatus,
    val earnedStars: Int
)

/**
 * Category-level progress summary shown on the Progress screen.
 */
data class CategoryProgress(
    val category: PuzzleCategory,
    val completedCount: Int,
    val totalCount: Int,
    val earnedStars: Int,
    val maxStars: Int
)

/**
 * Temporary Milestone 2 sample dataset so all UI screens and navigation flows
 * can be inspected and verified before Milestone 3 adds the full 15-puzzle engine.
 */
object Milestone2SampleCases {
    val sampleCases: List<MysteryCaseItem> = listOf(
        MysteryCaseItem(
            puzzle = Puzzle(
                id = "riddle_1",
                caseNumber = 1,
                title = "The Silent Witness",
                category = PuzzleCategory.RIDDLES,
                difficulty = DifficultyLevel.EASY,
                prompt = "I speak without a mouth and hear without ears. I have no body, yet I come alive with wind. What am I?",
                acceptedAnswers = listOf("echo", "an echo"),
                hints = listOf(
                    "Listen carefully in empty valleys or dark hallways.",
                    "It repeats your own words back to you.",
                    "A sound reflection bouncing off walls—starts with 'E'."
                ),
                explanation = "An echo is a sound wave reflected back to the listener, so it seems to speak and hear without a physical body.",
                basePoints = 100
            ),
            status = CaseStatus.UNLOCKED,
            earnedStars = 0
        ),
        MysteryCaseItem(
            puzzle = Puzzle(
                id = "number_1",
                caseNumber = 2,
                title = "The Vault Combination",
                category = PuzzleCategory.NUMBER_PUZZLES,
                difficulty = DifficultyLevel.EASY,
                prompt = "A detective finds a torn note beside the safe: 2, 6, 12, 20, 30, ?. What is the missing number?",
                acceptedAnswers = listOf("42"),
                hints = listOf(
                    "Look at how much is added from one number to the next.",
                    "The differences are +4, +6, +8, +10...",
                    "Add the next even difference (+12) to 30."
                ),
                explanation = "Each step adds the next even number (+4, +6, +8, +10, +12). So 30 + 12 = 42.",
                basePoints = 100
            ),
            status = CaseStatus.IN_PROGRESS,
            earnedStars = 0
        ),
        MysteryCaseItem(
            puzzle = Puzzle(
                id = "pattern_1",
                caseNumber = 3,
                title = "Footprints in Cipher",
                category = PuzzleCategory.PATTERN_RECOGNITION,
                difficulty = DifficultyLevel.MEDIUM,
                prompt = "Suspect log entries follow a code: AZ, BY, CX, DW, ?. Which two-letter pair comes next?",
                acceptedAnswers = listOf("ev"),
                hints = listOf(
                    "Examine the first letter and the second letter separately.",
                    "The first letters move forward: A, B, C, D...",
                    "The second letters move backward from Z: Z, Y, X, W..."
                ),
                explanation = "The first letter steps forward (A->E) while the second letter steps backward (Z->V), giving EV.",
                basePoints = 150
            ),
            status = CaseStatus.COMPLETED,
            earnedStars = 3
        ),
        MysteryCaseItem(
            puzzle = Puzzle(
                id = "riddle_2",
                caseNumber = 4,
                title = "The Locked Study",
                category = PuzzleCategory.RIDDLES,
                difficulty = DifficultyLevel.HARD,
                prompt = "The more of them you take, the more you leave behind. What are they?",
                acceptedAnswers = listOf("footsteps", "steps"),
                hints = listOf(
                    "Think about how a detective enters a dusty room.",
                    "Every time you move forward, you create one.",
                    "They mark the path you walked on the floor."
                ),
                explanation = "Footsteps are taken as you walk, yet each step leaves a print behind you.",
                basePoints = 200
            ),
            status = CaseStatus.LOCKED,
            earnedStars = 0
        )
    )
}
