package com.mysteryquest.app

import com.mysteryquest.app.navigation.NavRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Smoke tests verifying navigation route definitions and argument formatting.
 */
class FoundationSmokeTest {
    @Test
    fun navigationRoutesAreUniqueAndNonBlank() {
        val routes = listOf(
            NavRoutes.SPLASH,
            NavRoutes.HOME,
            NavRoutes.MYSTERY_MAP,
            NavRoutes.PUZZLE,
            NavRoutes.COMPLETION,
            NavRoutes.PROGRESS,
            NavRoutes.ALL_FINISHED
        )
        assertTrue(routes.all { it.isNotBlank() })
        assertEquals(routes.size, routes.toSet().size)
        assertEquals("puzzle/riddle_1", NavRoutes.puzzleRoute("riddle_1"))
        assertEquals("completion/riddle_1", NavRoutes.completionRoute("riddle_1"))
    }
}
