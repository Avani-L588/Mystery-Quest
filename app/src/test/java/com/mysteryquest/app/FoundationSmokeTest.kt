package com.mysteryquest.app

import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.Milestone2SampleCases
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.navigation.NavRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Smoke tests verifying Milestone 2 navigation routes and sample UI models.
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

    @Test
    fun sampleCasesCoverAllStatusesAndCategories() {
        val samples = Milestone2SampleCases.sampleCases
        assertEquals(CaseStatus.entries.toSet(), samples.map { it.status }.toSet())
        assertEquals(PuzzleCategory.entries.toSet(), samples.map { it.puzzle.category }.toSet())
    }
}
