package com.mysteryquest.app.data.puzzles

import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.Puzzle
import com.mysteryquest.app.data.models.PuzzleCategory

/**
 * Offline catalog of 15 predefined detective puzzles (5 per category),
 * covering Easy, Medium, and Hard difficulty levels.
 */
object PuzzleCatalog {

    val starterUnlockedIds: Set<String> = setOf("riddle_1", "number_1", "pattern_1")

    val allPuzzles: List<Puzzle> = listOf(
        // ==================== CATEGORY A: RIDDLES (5) ====================
        Puzzle(
            id = "riddle_1",
            caseNumber = 1,
            title = "The Silent Witness",
            category = PuzzleCategory.RIDDLES,
            difficulty = DifficultyLevel.EASY,
            prompt = "I speak without a mouth and hear without ears. I have no body, yet I come alive with wind. What am I?",
            acceptedAnswers = listOf("echo"),
            hints = listOf(
                "Listen carefully in empty valleys or stone hallways.",
                "It repeats whatever sound you make back to you.",
                "A reflected sound wave—one four-letter word starting with 'E'."
            ),
            explanation = "An echo is a sound wave reflected back to the listener, so it seems to speak and hear without a physical body.",
            basePoints = 100
        ),
        Puzzle(
            id = "riddle_2",
            caseNumber = 2,
            title = "Trail in the Dust",
            category = PuzzleCategory.RIDDLES,
            difficulty = DifficultyLevel.EASY,
            prompt = "The more of them you take, the more you leave behind. What are they?",
            acceptedAnswers = listOf("footsteps", "footstep", "steps", "step"),
            hints = listOf(
                "Think about how a suspect moves across a dusty floor.",
                "Every pace forward leaves another mark behind you.",
                "Plural word describing the prints or paces made while walking."
            ),
            explanation = "As you walk, you take footsteps—and each one leaves a print behind you.",
            basePoints = 100
        ),
        Puzzle(
            id = "riddle_3",
            caseNumber = 3,
            title = "The Timeless Suspect",
            category = PuzzleCategory.RIDDLES,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "I have hands that cannot clap and a face that never frowns, yet I never stop running unless I lose power. What am I?",
            acceptedAnswers = listOf("clock", "watch", "wristwatch"),
            hints = listOf(
                "Look on the detective's desk or on a wall.",
                "Its hands point to numbers arranged in a circle.",
                "An instrument used to tell the time of day."
            ),
            explanation = "A clock has a face and moving hands that indicate hours and minutes without ever clapping.",
            basePoints = 150
        ),
        Puzzle(
            id = "riddle_4",
            caseNumber = 4,
            title = "The Paperless City",
            category = PuzzleCategory.RIDDLES,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "I have cities with no houses, mountains with no trees, and water with no fish. What am I?",
            acceptedAnswers = listOf("map"),
            hints = listOf(
                "Every investigator uses one when tracking a suspect across town.",
                "It folds flat on a table and shows roads and borders.",
                "A three-letter drawing of geographic regions."
            ),
            explanation = "A map depicts cities, mountains, and oceans symbolically on paper or a screen without containing real houses, trees, or fish.",
            basePoints = 150
        ),
        Puzzle(
            id = "riddle_5",
            caseNumber = 5,
            title = "The Vanishing Clue",
            category = PuzzleCategory.RIDDLES,
            difficulty = DifficultyLevel.HARD,
            prompt = "A witness whispers: 'Say my name and I immediately break.' What is the witness referring to?",
            acceptedAnswers = listOf("silence"),
            hints = listOf(
                "Think about something fragile that is not made of glass.",
                "Speaking any word out loud destroys this state.",
                "Complete absence of sound—starts with 'S'."
            ),
            explanation = "Silence exists only as long as no sound is made; the moment you speak its name, silence is broken.",
            basePoints = 200
        ),

        // ==================== CATEGORY B: NUMBER PUZZLES (5) ====================
        Puzzle(
            id = "number_1",
            caseNumber = 6,
            title = "The Vault Combination",
            category = PuzzleCategory.NUMBER_PUZZLES,
            difficulty = DifficultyLevel.EASY,
            prompt = "A torn note beside the safe reads: 2, 6, 12, 20, 30, ?. What is the missing number?",
            acceptedAnswers = listOf("42"),
            hints = listOf(
                "Compare the difference between each pair of consecutive numbers.",
                "The gaps grow steadily: +4, +6, +8, +10...",
                "Add the next even gap (+12) to 30."
            ),
            explanation = "Each step adds the next even integer (+4, +6, +8, +10, +12). Adding 12 to 30 produces 42.",
            basePoints = 100
        ),
        Puzzle(
            id = "number_2",
            caseNumber = 7,
            title = "Midnight Locker Code",
            category = PuzzleCategory.NUMBER_PUZZLES,
            difficulty = DifficultyLevel.EASY,
            prompt = "Locker numbers along the suspect's corridor follow: 3, 6, 12, 24, 48, ?. Which locker comes next?",
            acceptedAnswers = listOf("96"),
            hints = listOf(
                "Check how each number relates to the one right before it by multiplication.",
                "Every term is multiplied by the same small whole number.",
                "Double the number 48."
            ),
            explanation = "Each locker number doubles the previous one (x2). Doubling 48 gives 96.",
            basePoints = 100
        ),
        Puzzle(
            id = "number_3",
            caseNumber = 8,
            title = "The Watchman's Ledger",
            category = PuzzleCategory.NUMBER_PUZZLES,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "Nightly patrol counts were recorded as: 1, 1, 2, 3, 5, 8, 13, ?. What is the next count?",
            acceptedAnswers = listOf("21"),
            hints = listOf(
                "Look at two consecutive numbers together rather than a single jump.",
                "Add each pair of adjacent numbers to see what comes right after them.",
                "Calculate 8 + 13."
            ),
            explanation = "This is the Fibonacci sequence, where each number equals the sum of the two preceding numbers (8 + 13 = 21).",
            basePoints = 150
        ),
        Puzzle(
            id = "number_4",
            caseNumber = 9,
            title = "The Broken Keypad",
            category = PuzzleCategory.NUMBER_PUZZLES,
            difficulty = DifficultyLevel.HARD,
            prompt = "A security keypad displays: 4, 9, 19, 39, 79, ?. Enter the next number in the code.",
            acceptedAnswers = listOf("159"),
            hints = listOf(
                "Look at the difference between terms: +5, +10, +20, +40...",
                "Notice each term is also double the previous term plus 1.",
                "Add +80 to 79 (or compute 79 x 2 + 1)."
            ),
            explanation = "Each step follows (previous x 2) + 1, or equivalently adds doubling differences (+5, +10, +20, +40, +80). So 79 + 80 = 159.",
            basePoints = 200
        ),
        Puzzle(
            id = "number_5",
            caseNumber = 10,
            title = "Square Evidence Lock",
            category = PuzzleCategory.NUMBER_PUZZLES,
            difficulty = DifficultyLevel.HARD,
            prompt = "Engraved inside a brass case are the numbers: 1, 4, 9, 16, 25, 36, ?. What number completes the engraving?",
            acceptedAnswers = listOf("49"),
            hints = listOf(
                "These numbers are not spaced evenly—think about multiplication by itself.",
                "1x1, 2x2, 3x3, 4x4, 5x5, 6x6...",
                "Compute 7 multiplied by 7."
            ),
            explanation = "The sequence lists perfect squares (1², 2², 3², 4², 5², 6²). The next square is 7² = 49.",
            basePoints = 200
        ),

        // ==================== CATEGORY C: PATTERN RECOGNITION (5) ====================
        Puzzle(
            id = "pattern_1",
            caseNumber = 11,
            title = "Mirror Cipher Pairs",
            category = PuzzleCategory.PATTERN_RECOGNITION,
            difficulty = DifficultyLevel.EASY,
            prompt = "Suspect log entries follow a code: AZ, BY, CX, DW, ?. Which two-letter pair comes next?",
            acceptedAnswers = listOf("ev"),
            hints = listOf(
                "Examine the first letter and the second letter of each pair separately.",
                "First letters step forward: A, B, C, D...",
                "Second letters step backward from Z: Z, Y, X, W... combine the 5th letter from A with the 5th from Z."
            ),
            explanation = "The first letter advances forward (A->B->C->D->E) while the second letter moves backward (Z->Y->X->W->V), forming EV.",
            basePoints = 100
        ),
        Puzzle(
            id = "pattern_2",
            caseNumber = 12,
            title = "Train Platform Schedule",
            category = PuzzleCategory.PATTERN_RECOGNITION,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "Station timestamps read: A2, C4, E6, G8, ?. What code appears at the next station?",
            acceptedAnswers = listOf("i10"),
            hints = listOf(
                "Split each code into its letter part and its number part.",
                "The letters skip one letter each time (A, C, E, G) and the numbers increase by 2.",
                "One letter after H paired with 8 + 2."
            ),
            explanation = "Letters advance by +2 in the alphabet (A, C, E, G -> I) and numbers increase by +2 (2, 4, 6, 8 -> 10), giving I10.",
            basePoints = 150
        ),
        Puzzle(
            id = "pattern_3",
            caseNumber = 13,
            title = "Calendar Alibi",
            category = PuzzleCategory.PATTERN_RECOGNITION,
            difficulty = DifficultyLevel.MEDIUM,
            prompt = "A suspect circled initials in a diary: J, F, M, A, M, J, J, ?. Which single letter comes next?",
            acceptedAnswers = listOf("a"),
            hints = listOf(
                "Look at the prompt title—this pattern comes from a calendar.",
                "Read the letters aloud as the starting letters of 12 time periods in a year.",
                "January, February, March, April, May, June, July... what is the next month's first letter?"
            ),
            explanation = "The letters are the initials of the months of the year in order. After July (J) comes August, which starts with A.",
            basePoints = 150
        ),
        Puzzle(
            id = "pattern_4",
            caseNumber = 14,
            title = "Compass Signal Code",
            category = PuzzleCategory.PATTERN_RECOGNITION,
            difficulty = DifficultyLevel.HARD,
            prompt = "A lighthouse flashes directions in sequence: N, E, S, W, N, E, S, ?. Which single-letter direction comes next?",
            acceptedAnswers = listOf("w"),
            hints = listOf(
                "Think of a standard magnetic compass turned clockwise.",
                "North -> East -> South -> ... then the cycle repeats.",
                "The direction opposite East on a compass rose."
            ),
            explanation = "The sequence cycles clockwise around the four cardinal compass points (North, East, South, West). After South comes West (W).",
            basePoints = 200
        ),
        Puzzle(
            id = "pattern_5",
            caseNumber = 15,
            title = "The Ciphered Initials",
            category = PuzzleCategory.PATTERN_RECOGNITION,
            difficulty = DifficultyLevel.HARD,
            prompt = "A final note holds the letter sequence: O, T, T, F, F, S, S, E, ?. Which single letter comes next?",
            acceptedAnswers = listOf("n"),
            hints = listOf(
                "Try counting aloud from 1 while looking at each letter.",
                "O = One, T = Two, T = Three, F = Four, F = Five...",
                "What is the first letter of the number after Eight?"
            ),
            explanation = "Each letter is the first letter of the English counting numbers: One, Two, Three, Four, Five, Six, Seven, Eight, Nine (N).",
            basePoints = 200
        )
    )

    fun findById(id: String): Puzzle? = allPuzzles.firstOrNull { it.id == id }

    fun puzzlesForCategory(category: PuzzleCategory): List<Puzzle> =
        allPuzzles.filter { it.category == category }

    /**
     * Returns the next sequential puzzle in the same category so solving a case
     * steadily unlocks deeper cases within that branch.
     */
    fun nextInCategory(puzzleId: String): Puzzle? {
        val current = findById(puzzleId) ?: return null
        val categoryList = puzzlesForCategory(current.category)
        val index = categoryList.indexOfFirst { it.id == puzzleId }
        return if (index >= 0 && index + 1 < categoryList.size) categoryList[index + 1] else null
    }
}
