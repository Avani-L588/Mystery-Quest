package com.mysteryquest.app.navigation

/**
 * Navigation route constants and argument helpers used by [MysteryQuestNavHost].
 */
object NavRoutes {
    const val SPLASH = "splash"
    const val HOME = "home"
    const val MYSTERY_MAP = "mystery_map"
    const val PUZZLE_ARG = "puzzleId"
    const val PUZZLE = "puzzle/{$PUZZLE_ARG}"
    const val COMPLETION = "completion/{$PUZZLE_ARG}"
    const val PROGRESS = "progress"
    const val ALL_FINISHED = "all_finished"

    fun puzzleRoute(puzzleId: String): String = "puzzle/$puzzleId"
    fun completionRoute(puzzleId: String): String = "completion/$puzzleId"
}
