package com.mysteryquest.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MysteryDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = MidnightBackground,
    primaryContainer = ElectricBlueDark,
    onPrimaryContainer = TextPrimary,
    secondary = MutedPurple,
    onSecondary = TextPrimary,
    tertiary = WarmGold,
    onTertiary = MidnightBackground,
    background = MidnightBackground,
    onBackground = TextPrimary,
    surface = CharcoalSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElevatedCardSurface,
    onSurfaceVariant = TextSecondary,
    outline = SubtleBorder,
    error = ErrorCoral,
    onError = MidnightBackground
)

/**
 * Applies the dark detective Material 3 theme across all Mystery Quest screens.
 */
@Composable
fun MysteryQuestTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MysteryDarkColorScheme,
        typography = MysteryTypography,
        content = content
    )
}
