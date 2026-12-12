package com.mysteryquest.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mysteryquest.app.data.models.CategoryProgress
import com.mysteryquest.app.data.models.DifficultyLevel
import com.mysteryquest.app.ui.components.CategoryBadge
import com.mysteryquest.app.ui.components.DetectiveBackground
import com.mysteryquest.app.ui.components.DetectiveCardContainer
import com.mysteryquest.app.ui.components.DetectiveStatCard
import com.mysteryquest.app.ui.components.DifficultyBadge
import com.mysteryquest.app.ui.theme.CharcoalSurface
import com.mysteryquest.app.ui.theme.ElectricBlue
import com.mysteryquest.app.ui.theme.ElevatedCardSurface
import com.mysteryquest.app.ui.theme.MidnightBackground
import com.mysteryquest.app.ui.theme.MutedPurple
import com.mysteryquest.app.ui.theme.SubtleBorder
import com.mysteryquest.app.ui.theme.SuccessGreen
import com.mysteryquest.app.ui.theme.WarmGold

/**
 * Screen 7: Progress Screen summarizing total score, completed puzzles, earned stars,
 * current adaptive difficulty, category-wise progress, and mystery unlock counts.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProgressScreen(
    totalScore: Int,
    completedCount: Int,
    totalCount: Int,
    earnedStars: Int,
    maxStars: Int,
    unlockedCount: Int,
    lockedCount: Int,
    currentDifficulty: DifficultyLevel,
    categoryProgressList: List<CategoryProgress>,
    onReturnToGameplay: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Detective Progress",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = CharcoalSurface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        DetectiveBackground(modifier = Modifier.padding(innerPadding)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetectiveStatCard(
                        label = "Total Points",
                        value = "$totalScore",
                        accentColor = WarmGold,
                        modifier = Modifier.weight(1f)
                    )
                    DetectiveStatCard(
                        label = "Solved Cases",
                        value = "$completedCount / $totalCount",
                        accentColor = SuccessGreen,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    DetectiveStatCard(
                        label = "Earned Stars",
                        value = "$earnedStars / $maxStars",
                        accentColor = ElectricBlue,
                        modifier = Modifier.weight(1f)
                    )
                    DetectiveStatCard(
                        label = "Unlocked Cases",
                        value = "$unlockedCount (Locked: $lockedCount)",
                        accentColor = MutedPurple,
                        modifier = Modifier.weight(1f)
                    )
                }

                DetectiveCardContainer(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ElevatedCardSurface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Current Adaptive Difficulty",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Adjusts automatically based on your accuracy & hints",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        DifficultyBadge(difficulty = currentDifficulty)
                    }
                }

                DetectiveCardContainer(
                    modifier = Modifier.fillMaxWidth(),
                    containerColor = ElevatedCardSurface
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Category Breakdown",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )

                        categoryProgressList.forEach { cat ->
                            val fraction = if (cat.totalCount > 0) {
                                cat.completedCount.toFloat() / cat.totalCount.toFloat()
                            } else {
                                0f
                            }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CategoryBadge(category = cat.category)
                                    Text(
                                        text = "${cat.completedCount}/${cat.totalCount} solved • ${cat.earnedStars}/${cat.maxStars} ★",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp)),
                                    color = ElectricBlue,
                                    trackColor = SubtleBorder
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Button(
                    onClick = onReturnToGameplay,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ElectricBlue,
                        contentColor = MidnightBackground
                    )
                ) {
                    Text("Return to Mystery Map", style = MaterialTheme.typography.labelLarge)
                }
            }
        }
    }
}
