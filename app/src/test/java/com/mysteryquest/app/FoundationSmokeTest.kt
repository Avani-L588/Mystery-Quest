package com.mysteryquest.app

import com.mysteryquest.app.navigation.NavRoutes
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Smoke tests verifying Milestone 1 route definitions are distinct and non-empty.
 */
class FoundationSmokeTest {
    @Test
    fun navigationRoutesAreUniqueAndNonBlank() {
        val routes = listOf(
            NavRoutes.SPLASH,
            NavRoutes.HOME,
            NavRoutes.MYSTERY_MAP,
            NavRoutes.PROGRESS
        )
        assertTrue(routes.all { it.isNotBlank() })
        assertEquals(routes.size, routes.toSet().size)
    }
}
