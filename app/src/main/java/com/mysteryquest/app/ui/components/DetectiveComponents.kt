package com.mysteryquest.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.mysteryquest.app.data.models.CaseStatus
import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.data.models.PuzzleCategory
import com.mysteryquest.app.ui.theme.CharcoalSurface
import com.mysteryquest.app.ui.theme.ElectricBlue
import com.mysteryquest.app.ui.theme.ElevatedCardSurface
import com.mysteryquest.app.ui.theme.ErrorCoral
import com.mysteryquest.app.ui.theme.LockedGrey
import com.mysteryquest.app.ui.theme.MidnightBackground
import com.mysteryquest.app.ui.theme.MutedPurple
import com.mysteryquest.app.ui.theme.SubtleBorder
import com.mysteryquest.app.ui.theme.SuccessGreen
import com.mysteryquest.app.ui.theme.WarmGold

/**
 * Offline detective atmosphere background drawn using Compose Canvas (no external image assets).
 */
@Composable
fun DetectiveBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier = modifier.fillMaxSize()) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawRect(color = MidnightBackground)

            // Subtle electric-blue spotlight near top right
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(ElectricBlue.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.12f),
                    radius = size.minDimension * 0.75f
                ),
                center = Offset(size.width * 0.85f, size.height * 0.12f),
                radius = size.minDimension * 0.75f
            )

            // Subtle muted-purple glow near bottom left
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(MutedPurple.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.15f, size.height * 0.88f),
                    radius = size.minDimension * 0.70f
                ),
                center = Offset(size.width * 0.15f, size.height * 0.88f),
                radius = size.minDimension * 0.70f
            )
        }
        content()
    }
}

@Composable
fun CategoryBadge(
    category: PuzzleCategory,
    modifier: Modifier = Modifier
) {
    val accent = when (category) {
        PuzzleCategory.RIDDLES -> MutedPurple
        PuzzleCategory.NUMBER_PUZZLES -> ElectricBlue
        PuzzleCategory.PATTERN_RECOGNITION -> WarmGold
    }
    PillBadge(text = category.displayName, accentColor = accent, modifier = modifier)
}

@Composable
fun DifficultyBadge(
    difficulty: DifficultyLevel,
    modifier: Modifier = Modifier
) {
    val accent = when (difficulty) {
        DifficultyLevel.EASY -> SuccessGreen
        DifficultyLevel.MEDIUM -> WarmGold
        DifficultyLevel.HARD -> ErrorCoral
    }
    PillBadge(text = difficulty.displayName, accentColor = accent, modifier = modifier)
}

@Composable
fun CaseStatusBadge(
    status: CaseStatus,
    modifier: Modifier = Modifier
) {
    val accent = when (status) {
        CaseStatus.LOCKED -> LockedGrey
        CaseStatus.UNLOCKED -> ElectricBlue
        CaseStatus.IN_PROGRESS -> WarmGold
        CaseStatus.COMPLETED -> SuccessGreen
    }
    PillBadge(text = status.label, accentColor = accent, modifier = modifier)
}

@Composable
fun PillBadge(
    text: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = accentColor.copy(alpha = 0.15f),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.55f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun StarRow(
    earnedStars: Int,
    maxStars: Int = 3,
    starSize: Dp = 18.dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (index in 1..maxStars) {
            val isEarned = index <= earnedStars
            Icon(
                imageVector = if (isEarned) Icons.Filled.Star else Icons.Outlined.StarBorder,
                contentDescription = if (isEarned) "Earned star" else "Empty star",
                tint = if (isEarned) WarmGold else LockedGrey,
                modifier = Modifier.size(starSize)
            )
        }
    }
}

@Composable
fun DetectiveStatCard(
    label: String,
    value: String,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = ElevatedCardSurface),
        border = BorderStroke(1.dp, SubtleBorder)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun DetectiveCardContainer(
    modifier: Modifier = Modifier,
    borderColor: Color = SubtleBorder,
    containerColor: Color = CharcoalSurface,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = containerColor),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(16.dp)
    ) {
        content()
    }
}
