package com.mysteryquest.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.mysteryquest.app.data.models.CompletionSummary
import com.mysteryquest.app.ui.components.DetectiveBackground
import com.mysteryquest.app.ui.components.DetectiveCardContainer
import com.mysteryquest.app.ui.components.DetectiveStatCard
import com.mysteryquest.app.ui.components.DifficultyBadge
import com.mysteryquest.app.ui.components.StarRow
import com.mysteryquest.app.ui.theme.CharcoalSurface
import com.mysteryquest.app.ui.theme.ElectricBlue
import com.mysteryquest.app.ui.theme.ElevatedCardSurface
import com.mysteryquest.app.ui.theme.MidnightBackground
import com.mysteryquest.app.ui.theme.MutedPurple
import com.mysteryquest.app.ui.theme.SuccessGreen
import com.mysteryquest.app.ui.theme.WarmGold

/**
 * Screen 6: Puzzle Completion Screen displaying points, stars, confirmed answer,
 * explanation, transparent adaptive difficulty status, and continuation controls.
 */
@Composable
fun PuzzleCompletionScreen(
    summary: CompletionSummary,
    onContinueNext: () -> Unit,
    onBackToMap: () -> Unit
) {
    val puzzle = summary.puzzle

    DetectiveBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(84.dp),
                shape = CircleShape,
                color = SuccessGreen.copy(alpha = 0.16f),
                border = BorderStroke(2.dp, SuccessGreen)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.CheckCircle,
                        contentDescription = "Case Solved",
                        tint = SuccessGreen,
                        modifier = Modifier.size(46.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Case #${puzzle.caseNumber} Solved!",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = puzzle.title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (summary.wasAlreadyCompleted) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Replayed case — no duplicate points awarded",
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricBlue
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StarRow(earnedStars = summary.starsEarned, starSize = 34.dp)

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetectiveStatCard(
                    label = "Points Awarded",
                    value = "+${summary.pointsEarned} pts",
                    accentColor = WarmGold,
                    modifier = Modifier.weight(1f)
                )
                DetectiveStatCard(
                    label = "Stars Earned",
                    value = "${summary.starsEarned} / 3",
                    accentColor = SuccessGreen,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            DetectiveCardContainer(
                modifier = Modifier.fillMaxWidth(),
                borderColor = ElectricBlue.copy(alpha = 0.5f),
                containerColor = ElevatedCardSurface
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Verified Answer",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = puzzle.acceptedAnswers.firstOrNull()?.replaceFirstChar { it.uppercase() } ?: "",
                        style = MaterialTheme.typography.titleLarge,
                        color = WarmGold,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Case Explanation",
                        style = MaterialTheme.typography.labelLarge,
                        color = ElectricBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = puzzle.explanation,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (summary.difficultyFeedback.isNotBlank()) {
                Spacer(modifier = Modifier.height(14.dp))
                DetectiveCardContainer(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = MutedPurple.copy(alpha = 0.5f),
                    containerColor = CharcoalSurface
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Adaptive Difficulty",
                                style = MaterialTheme.typography.labelLarge,
                                color = MutedPurple
                            )
                            DifficultyBadge(difficulty = summary.updatedDifficulty)
                        }
                        Text(
                            text = summary.difficultyFeedback,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onContinueNext,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = MidnightBackground
                )
            ) {
                Text("Continue Investigation", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onBackToMap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Back to Mystery Map", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
