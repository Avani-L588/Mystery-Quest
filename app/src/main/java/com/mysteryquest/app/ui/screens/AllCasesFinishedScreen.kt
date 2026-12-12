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
import androidx.compose.material.icons.filled.EmojiEvents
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
import com.mysteryquest.app.ui.components.DetectiveBackground
import com.mysteryquest.app.ui.components.DetectiveCardContainer
import com.mysteryquest.app.ui.components.DetectiveStatCard
import com.mysteryquest.app.ui.theme.ElectricBlue
import com.mysteryquest.app.ui.theme.ElevatedCardSurface
import com.mysteryquest.app.ui.theme.MidnightBackground
import com.mysteryquest.app.ui.theme.WarmGold

/**
 * Screen 8: All-Cases-Finished celebration state when all mysteries are completed.
 * Allows revisiting completed cases without awarding duplicate points.
 */
@Composable
fun AllCasesFinishedScreen(
    finalScore: Int,
    totalStars: Int,
    maxStars: Int,
    totalCompleted: Int,
    onRevisitMap: () -> Unit,
    onBackHome: () -> Unit
) {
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
                modifier = Modifier.size(96.dp),
                shape = CircleShape,
                color = WarmGold.copy(alpha = 0.16f),
                border = BorderStroke(2.dp, WarmGold)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.EmojiEvents,
                        contentDescription = "Master Detective Trophy",
                        tint = WarmGold,
                        modifier = Modifier.size(52.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "All Mysteries Solved!",
                style = MaterialTheme.typography.headlineLarge,
                color = WarmGold,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = "Congratulations, Chief Detective! You have cracked every single case across Riddles, Number Puzzles, and Pattern Recognition.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DetectiveStatCard(
                    label = "Final Score",
                    value = "$finalScore pts",
                    accentColor = WarmGold,
                    modifier = Modifier.weight(1f)
                )
                DetectiveStatCard(
                    label = "Total Stars",
                    value = "$totalStars / $maxStars",
                    accentColor = ElectricBlue,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            DetectiveCardContainer(
                modifier = Modifier.fillMaxWidth(),
                containerColor = ElevatedCardSurface
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Investigation Summary",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Completed $totalCompleted mysteries. You can revisit any case on the Mystery Map to review its clues and explanation (completed puzzles do not award duplicate points).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = onRevisitMap,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = ElectricBlue,
                    contentColor = MidnightBackground
                )
            ) {
                Text("Revisit Cases on Map", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = onBackHome,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Return Home", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
